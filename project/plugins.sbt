addSbtPlugin("com.eed3si9n" % "sbt-buildinfo" % "0.14.0")
addSbtPlugin("com.thesamet" % "sbt-protoc-gen-project" % "0.2.0")
addSbtPlugin("org.http4s" % "sbt-http4s-org" % "2.0.7")
addSbtPlugin("org.scala-js" % "sbt-scalajs" % "1.23.0")
addSbtPlugin("org.scala-native" % "sbt-scala-native" % "0.5.13")
addSbtPlugin("org.typelevel" % "sbt-typelevel-mergify" % "0.8.7")

libraryDependencies += "com.thesamet.scalapb" %% "compilerplugin" % "0.11.22"
