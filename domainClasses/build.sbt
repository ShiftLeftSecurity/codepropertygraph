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

/* The scaladoc for the generated domain classes is ~16MB (roughly two thirds of a full release), and this module is
 * generated code - the generated sources are published as -sources.jar. To keep within Maven Central's monthly
 * publishing limits (https://central.sonatype.org/publish/maven-central-publishing-limits/) we only publish a
 * placeholder javadoc jar, which Central requires but does not inspect. */
Compile / packageDoc / mappings := {
  val placeholder = (Compile / target).value / "javadoc-placeholder" / "README.txt"
  IO.write(
    placeholder,
    "API documentation is not published for this module, because it only contains generated code (and would be ~16MB).\n" +
      "Please refer to the -sources.jar, or generate it from the schema: https://github.com/ShiftLeftSecurity/codepropertygraph\n"
  )
  Seq(placeholder -> "README.txt")
}
