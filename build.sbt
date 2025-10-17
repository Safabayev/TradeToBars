ThisBuild / version := "0.1.0"

ThisBuild / scalaVersion := "2.13.16"

lazy val root = (project in file("."))
  .settings(
    name := "TradeToBars",
    version := "0.1.0",

    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-core"   % "2.13.0",   // Cats Core
      "org.typelevel" %% "cats-effect" % "3.6.3",    // Cats Effect 3
      "org.scalatest" %% "scalatest"   % "3.2.19" % Test
    )
  )
