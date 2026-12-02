// ─────────────────────────────────────────────────────────────────────────────
// scala-cli project for the Scala + ZIO syntax showcase.
//
// Every demo file has its own package, so every entry point can simply be called
// `run`. Pick one with -M (main class) = <package>.run or <package>.Main:
//   scala-cli run . -M basics.strings.run       (Scala files: @main def run())
//   scala-cli run . -M effects.errors.Main      (ZIO files: object Main extends ZIOAppDefault)
// Run every test spec:
//   scala-cli test .
// Open a REPL with everything on the classpath:
//   scala-cli repl .
// ─────────────────────────────────────────────────────────────────────────────

//> using scala 3.10.1
//> using jvm 17

// No -Werror here: some files show warnings on purpose (e.g. non-exhaustive match).
//> using options -deprecation -feature

//> using dep dev.zio::zio:2.1.27
//> using dep dev.zio::zio-http:3.11.6

//> using test.dep dev.zio::zio-test:2.1.27
//> using test.dep dev.zio::zio-test-sbt:2.1.27
//> using testFramework zio.test.sbt.ZTestFramework
