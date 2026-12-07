# Errors

The status of a request is represented by `GrpcStatus`, which has a `GrpcStatusCode`, and optionally a message and details. There are `GrpcStatus` values for every status code, like `GrpcStatus.NotFound`, and a message can be added using `withMessage`. To fail with a status other than `Ok`, use `toException` to get a `GrpcStatusException` for the status.

## Servers

When a service fails with a `GrpcStatusException`, the request gets the status of the exception. For example, the following service responds with an `InvalidArgument` status for requests without a name.

```scala mdoc:silent
import cats.effect.IO
import hello.greeter.Greeter
import hello.greeter.HelloReply
import hello.greeter.HelloRequest
import org.http4s.Headers
import org.http4s.grpc.GrpcStatus

object NamedGreeter extends Greeter[IO] {
  override def sayHello(request: HelloRequest, ctx: Headers): IO[HelloReply] =
    if (request.name.isEmpty)
      IO.raiseError(GrpcStatus.InvalidArgument.withMessage("Missing name").toException)
    else
      IO.pure(HelloReply(s"Hello, ${request.name}!"))
}
```

Other errors give an `Unknown` status with the error as message.

## Clients

When a response has a status other than `Ok`, the request fails with a `GrpcStatusException`. The status of the response is available using `status` on the exception.

```scala mdoc:silent
import org.http4s.grpc.GrpcStatusCode
import org.http4s.grpc.GrpcStatusException

def sayHelloOrDefault(greeter: Greeter[IO], name: String): IO[HelloReply] =
  greeter.sayHello(HelloRequest(name), Headers.empty).recover {
    case GrpcStatusException(status) if status.code == GrpcStatusCode.InvalidArgument =>
      HelloReply("Hello!")
  }
```

## Details

Following the [richer error model](https://grpc.io/docs/guides/error/#richer-error-model), details can be added to a status as Protobuf messages using `addDetails`. Standard details, like `BadRequest`, are available in the ScalaPB [common protos](https://github.com/scalapb/common-protos).

```scala mdoc:silent
import com.google.rpc.error_details.BadRequest
import com.google.rpc.error_details.BadRequest.FieldViolation

val invalidName: GrpcStatus =
  GrpcStatus.InvalidArgument
    .withMessage("Invalid name")
    .addDetails(BadRequest(Seq(FieldViolation(field = "name", description = "Missing name"))))
```

Details are available on received statuses using `details`. Messages are packed as `Any` messages, so check their types with `is` and use `unpack` to get the messages.

```scala mdoc:silent
def fieldViolations(status: GrpcStatus): List[FieldViolation] =
  status.details.toList
    .flatMap(_.details)
    .filter(_.is[BadRequest])
    .flatMap(_.unpack[BadRequest].fieldViolations)
```
