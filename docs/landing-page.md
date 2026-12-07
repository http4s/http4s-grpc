{%
  laika.firstHeaderAsTitle = false
  laika.template = "/helium/templates/landing.template.html"
%}

[![Typelevel Organization Project](https://img.shields.io/badge/typelevel-organization%20project-ff6169)](https://typelevel.org)
[![GitHub Actions](https://img.shields.io/github/actions/workflow/status/http4s/http4s-grpc/ci.yml?branch=main)](https://github.com/http4s/http4s-grpc/actions)
[![Discord](https://img.shields.io/discord/632277896739946517?color=5865f2)](https://discord.gg/md6eEqBfNE)
[![Version](https://img.shields.io/maven-central/v/org.http4s/http4s-grpc_3?label=version&color=orange)](https://index.scala-lang.org/http4s/http4s-grpc)

Pure [gRPC](https://grpc.io) for [http4s](https://http4s.org), with clients and servers generated from [Protobuf](https://protobuf.dev).

Project is under active development. Feedback and contributions welcome.

### Getting Started

To get started with [sbt](https://scala-sbt.org), add the following line to `project/plugins.sbt`.

```scala
addSbtPlugin("@ORGANIZATION@" % "@PLUGIN_MODULE_NAME@" % "@VERSION@")
```

Published for sbt 1.x and 2.x, with code generated for Scala @SCALA_PUBLISH_VERSIONS@, [Scala.js](https://www.scala-js.org) @SCALA_JS_MAJOR_MINOR_VERSION@ and [Scala Native](https://scala-native.org) @SCALA_NATIVE_MAJOR_MINOR_VERSION@.

For changes between versions, please refer to the [release notes](https://github.com/http4s/http4s-grpc/releases).
