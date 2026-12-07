# Quick Example

Following is an example of a `Greeter` service, defined in a `src/main/protobuf/greeter.proto` file.

```protobuf
syntax = "proto3";

package hello;

service Greeter {
  rpc SayHello (HelloRequest) returns (HelloReply);
}

message HelloRequest {
  string name = 1;
}

message HelloReply {
  string message = 1;
}
```

With the sbt plugin [set up](code-generation.md), a `Greeter` trait is generated for the service. Following is an implementation of the service, and a server using [Ember](https://http4s.org/v0.23/docs/integrations.html#ember) with HTTP/2 which serves the routes from `Greeter.toRoutes`.

```scala mdoc:silent
import cats.effect.IO
import cats.effect.IOApp
import com.comcast.ip4s.*
import hello.greeter.Greeter
import hello.greeter.HelloReply
import hello.greeter.HelloRequest
import org.http4s.Headers
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.syntax.all.*

object GreeterImpl extends Greeter[IO] {
  override def sayHello(request: HelloRequest, ctx: Headers): IO[HelloReply] =
    IO.pure(HelloReply(s"Hello, ${request.name}!"))
}

object Server extends IOApp.Simple {
  override def run: IO[Unit] =
    EmberServerBuilder
      .default[IO]
      .withHttp2
      .withPort(port"9000")
      .withHttpApp(Greeter.toRoutes(GreeterImpl).orNotFound)
      .build
      .useForever
}
```

Following is a client for the service using `Greeter.fromClient`, which sends a request to the server and prints the reply.

```scala mdoc:silent
import org.http4s.ember.client.EmberClientBuilder

object Client extends IOApp.Simple {
  override def run: IO[Unit] =
    EmberClientBuilder.default[IO].withHttp2.build.use { client =>
      val greeter = Greeter.fromClient(client, uri"http://localhost:9000")
      greeter.sayHello(HelloRequest("World"), Headers.empty).flatMap(IO.println)
    }
}
```
