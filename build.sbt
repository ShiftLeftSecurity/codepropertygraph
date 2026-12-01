name := "codepropertygraph"

// parsed by project/Versions.scala, updated by updateDependencies.sh
val flatgraphVersion = "0.1.36"

inThisBuild(
  List(
    organization       := "io.shiftleft",
    scalaVersion       := "3.9.0",
    resolvers ++= Seq(Resolver.mavenLocal, "Sonatype OSS" at "https://oss.sonatype.org/content/repositories/public"),
    packageDoc / publishArtifact := true,
    packageSrc / publishArtifact := true,
    // the test classes themselves are not published, so don't publish their sources/javadoc either
    Test / packageDoc / publishArtifact := false,
    Test / packageSrc / publishArtifact := false,
    scmInfo := Some(
      ScmInfo(
        url("https://github.com/ShiftLeftSecurity/codepropertygraph"),
        "scm:git@github.com:ShiftLeftSecurity/codepropertygraph.git"
      )
    ),
    homepage := Some(url("https://github.com/ShiftLeftSecurity/codepropertygraph/")),
    licenses := List("Apache-2.0" -> url("http://www.apache.org/licenses/LICENSE-2.0")),
    developers := List(
      /* sonatype requires this to be non-empty */
      Developer("fabsx00", "Fabian Yamaguchi", "fabs@shiftleft.io", url("https://github.com/fabsx00")),
      Developer("ml86", "Markus Lottmann", "markus@shiftleft.io", url("https://github.com/ml86")),
      Developer(
        "mpollmeier",
        "Michael Pollmeier",
        "michael@michaelpollmeier.com",
        url("http://www.michaelpollmeier.com/")
      )
    )
  )
)

ThisBuild / publishTo             := sonatypePublishToBundle.value
ThisBuild/sonatypeCredentialHost := "central.sonatype.com"
ThisBuild / sonatypeTimeoutMillis := 7200000 // double the default close timeout
ThisBuild / Test / fork           := true
ThisBuild / Test / javaOptions += s"-Dlog4j2.configurationFile=file:${(ThisBuild / baseDirectory).value}/resources/log4j2-test.xml"
// If we fork we immediately stumble upon https://github.com/sbt/sbt/issues/3892 and https://github.com/sbt/sbt/issues/3892
ThisBuild / Test / javaOptions += s"-Duser.dir=${(ThisBuild / baseDirectory).value}"

ThisBuild / libraryDependencies ++= Seq(
  "org.apache.logging.log4j" % "log4j-slf4j2-impl" % "2.19.0" % Optional,
  "org.apache.logging.log4j" % "log4j-core"        % "2.19.0" % Optional,
  // `Optional` means "not transitive", but still included in "stage/lib"
)

name           := "codepropertygraph"
publish / skip := true

lazy val schema            = Projects.schema
lazy val domainClasses     = Projects.domainClasses
lazy val protoBindings     = Projects.protoBindings
lazy val codepropertygraph = Projects.codepropertygraph
lazy val schema2json       = Projects.schema2json

ThisBuild / scalacOptions ++= Seq(
  "-release", "17",
  "-deprecation",
  "-feature",
  // "-explain",
  // "-Xfatal-warnings",
  // "-Wconf:cat=deprecation:w,any:e",
  "-Wconf:msg=Implicit parameters should be provided with a `using` clause:s",
  "-language:implicitConversions",
  "-no-indent", // Require classical {...} syntax, indentation is not significant.
  "-old-syntax" // Require `(...)` around conditions.
)

ThisBuild / javacOptions ++= Seq(
  "-g", // debug symbols
  "--release", "17"
)

Global / onChangedBuildSource := ReloadOnSourceChanges
Global / onLoad := {
  assert(GitLFSUtils.isGitLFSEnabled(), "You need to install git-lfs and run 'git lfs pull'")
  (Global / onLoad).value
}
