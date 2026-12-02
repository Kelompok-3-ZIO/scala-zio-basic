// Wiring the services together in different ways.
// Run: scala-cli run . -M layers.Main
package layers

import zio.*

/** Prints a section header (as an effect, so it fits in a for-comprehension). */
def section(title: String): UIO[Unit] =
  ZIO.succeed(println(s"\n── $title ${"─" * (60 - title.length).max(0)}"))

object Main extends ZIOAppDefault:

  def run =
    for
      _ <- section("provide: automatic wiring (the order does not matter)")
      _ <- program.provide(
             Database.layer,
             UserService.layer,
             ConsoleNotifier.layer,
             InMemoryUserRepo.layer,
             NotifierConfig.layer
           )

      _ <- section("manual composition with ++ and >>>")
      _ <- program.provide(manualUserService, Database.layer)

      _ <- section("swapping one implementation (a recording notifier)")
      sent <- Ref.make(List.empty[String])
      _ <- program.provide(
             Database.layer,
             UserService.derived,
             InMemoryUserRepo.layer,
             ZLayer.succeed[Notifier](RecordingNotifier(sent))
           )
      messages <- sent.get
      _ <- ZIO.succeed(println(s"  recorded: ${messages.reverse}"))

      _ <- section("provideSome: provide part, leave the rest for later")
      partly: ZIO[Database, String, Unit] = program.provideSome[Database](manualUserService)
      _ <- partly.provide(Database.layer)

      _ <- section("config from environment variables")
      home <- ZIO.config(Config.string("HOME").withDefault("unknown"))
      port <- ZIO.config(Config.int("PORT").withDefault(8080))
      _ <- ZIO.succeed(println(s"  HOME=$home PORT=$port"))
    yield ()
