# Servers

Use `toRoutes` on the generated companion object of a service to get `HttpRoutes` for an implementation of the service. The routes can be served with a server with HTTP/2 support, like [Ember](https://http4s.org/v0.23/docs/integrations.html#ember) using `withHttp2`.

```scala mdoc:silent
import cats.effect.IO
import cats.effect.Resource
import com.comcast.ip4s.*
import hello.greeter.Greeter
import hello.greeter.HelloReply
import hello.greeter.HelloRequest
import org.http4s.Headers
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.server.Server
import org.http4s.syntax.all.*

object GreeterImpl extends Greeter[IO] {
  override def sayHello(request: HelloRequest, ctx: Headers): IO[HelloReply] =
    IO.pure(HelloReply(s"Hello, ${request.name}!"))
}

val server: Resource[IO, Server] =
  EmberServerBuilder
    .default[IO]
    .withHttp2
    .withPort(port"9000")
    .withHttpApp(Greeter.toRoutes(GreeterImpl).orNotFound)
    .build
```

Requests for unknown methods of the service get an `Unimplemented` status, while requests for other services are not handled by the routes. Routes for multiple services can be combined with `<+>`.

Note the routes respond to any request that is not a gRPC request with `405 Method Not Allowed` or `415 Unsupported Media Type`, so combine other routes before them.

## Context

Service implementations get request headers as context by default. Instead, implement `WithContext` to use another type of context, and provide a function deriving the context from requests to `toRoutes`. If deriving the context fails with a `GrpcStatusException`, the request gets the status of the exception. For example, the following service has the user sending the request as context.

```scala mdoc:silent
import org.http4s.HttpRoutes
import org.http4s.Request
import org.http4s.grpc.GrpcStatus
import org.typelevel.ci.*

final case class User(name: String)

object UserGreeter extends Greeter.WithContext[IO, User] {
  override def sayHello(request: HelloRequest, user: User): IO[HelloReply] =
    IO.pure(HelloReply(s"Hello, ${request.name}! Regards, ${user.name}"))
}

def authenticate(request: Request[IO]): IO[User] =
  request.headers.get(ci"x-user") match {
    case Some(values) => IO.pure(User(values.head.value))
    case None => IO.raiseError(GrpcStatus.Unauthenticated.withMessage("Missing user").toException)
  }

val userRoutes: HttpRoutes[IO] =
  Greeter.toRoutes(UserGreeter, authenticate)
```

## Deadlines

When a request has a `grpc-timeout` header, the response is subject to the timeout. If the timeout is exceeded, the request gets a `DeadlineExceeded` status.

## Message Size

By default, messages larger than 4 MiB are rejected with a `ResourceExhausted` status. Use `toRoutes` with `maxMessageSize` to change the maximum size of received messages, in bytes.

```scala mdoc:silent
val largeMessageRoutes: HttpRoutes[IO] =
  Greeter.toRoutes(GreeterImpl, maxMessageSize = 16 * 1024 * 1024)
```

## Errors

To respond with a status other than `Ok`, fail with a `GrpcStatusException`, as described in [errors](errors.md). Other errors give an `Unknown` status with the error as message, and cancellation gives a `Cancelled` status.
