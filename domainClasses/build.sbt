name := "codepropertygraph-domain-classes"

libraryDependencies ++= Seq(
  "io.joern" %% "flatgraph-core" % Versions.flatgraph,
  "io.joern" %% "flatgraph-help" % Versions.flatgraph,
)

lazy val generatedSrcDir = settingKey[File]("root for generated sources - we want to check those in")
generatedSrcDir := (Compile/sourceDirectory).value / "generated"
Compile/unmanagedSourceDirectories += generatedSrcDir.value
Compile/compile := (Compile/compile).dependsOn(Projects.schema/Compile/generateDomainClasses).value

/* generated sources occasionally have some warnings..
 * we're trying to minimise them on a best effort basis, but don't want
 * to fail the build because of them */
Compile / scalacOptions --= Seq("-Wconf:cat=deprecation:w,any:e", "-Wunused", "-Ywarn-unused")

// TODO uncomment, or rather find a better way to delete the generated files on `sbt clean`...
// this is just a temporarily commented out to fix the release build...
// minified command that fails if the below line isn't commented: `sbt clean doc`
// cleanFiles += baseDirectory.value / "src/main/generated"

/* This module only contains generated code, which is published as -sources.jar. Maven Central requires a javadoc jar
 * but does not inspect its contents, so we publish a placeholder instead of the generated scaladoc. */
Compile / packageDoc / mappings := {
  val placeholder = (Compile / target).value / "javadoc-placeholder" / "README.txt"
  IO.write(
    placeholder,
    "API documentation is not published for this module, because it only contains generated code.\n" +
      "Please refer to the -sources.jar, or generate it from the schema: https://github.com/ShiftLeftSecurity/codepropertygraph\n"
  )
  Seq(placeholder -> "README.txt")
}
