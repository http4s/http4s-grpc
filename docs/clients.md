# Clients

Use `fromClient` on the generated companion object of a service to create a client for the service, from an http4s `Client` and server base `Uri`. The client must support HTTP/2, like [Ember](https://http4s.org/v0.23/docs/integrations.html#ember) using `withHttp2`.

```scala mdoc:silent
import cats.effect.IO
import cats.effect.Resource
import hello.greeter.Greeter
import hello.greeter.HelloReply
import hello.greeter.HelloRequest
import org.http4s.Headers
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.syntax.all.*

val greeter: Resource[IO, Greeter[IO]] =
  EmberClientBuilder
    .default[IO]
    .withHttp2
    .build
    .map(client => Greeter.fromClient(client, uri"http://localhost:9000"))
```

## Headers

Methods take `Headers` as context, which are sent with the request. For example, the following request includes a header with the name of the user.

```scala mdoc:silent
def sayHello(greeter: Greeter[IO]): IO[HelloReply] =
  greeter.sayHello(HelloRequest("World"), Headers("x-user" -> "Alice"))
```

## Context

Instead of headers, another type of context can be used by providing a function which turns the context into headers. The client is then a `WithContext` client for the type of context.

```scala mdoc:silent
import org.http4s.client.Client

final case class User(name: String)

def userGreeter(client: Client[IO]): Greeter.WithContext[IO, User] =
  Greeter.fromClient(
    client,
    uri"http://localhost:9000",
    (user: User) => IO.pure(Headers("x-user" -> user.name))
  )
```

## Deadlines

To set a deadline for a request, include a `grpc-timeout` header using `GrpcTimeout`. The timeout is enforced by the server. To also time out on the client, use `timeout` on the request.

```scala mdoc:silent
import org.http4s.grpc.codecs.NamedHeaders.GrpcTimeout
import scala.concurrent.duration.*

def sayHelloWithin(greeter: Greeter[IO]): IO[HelloReply] =
  greeter.sayHello(HelloRequest("World"), Headers(GrpcTimeout(5.seconds)))
```

## Message Size

By default, received messages larger than 4 MiB fail with a `ResourceExhausted` status. Use `fromClient` with `maxMessageSize` to change the maximum size of received messages, in bytes.

```scala mdoc:silent
def largeMessageGreeter(client: Client[IO]): Greeter[IO] =
  Greeter.fromClient(client, uri"http://localhost:9000", maxMessageSize = 16 * 1024 * 1024)
```

## Errors

When a response has a status other than `Ok`, the request fails with a `GrpcStatusException`, as described in [errors](errors.md).
