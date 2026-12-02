// Time through Clock (so tests can control it) and ZIO's built-in logging.
// Run: scala-cli run . -M effects.clocklogging.Main
package effects.clocklogging

import zio.*

/** Prints a section header (as an effect, so it fits in a for-comprehension). */
def section(title: String): UIO[Unit] =
  ZIO.succeed(println(s"\n── $title ${"─" * (60 - title.length).max(0)}"))

object Main extends ZIOAppDefault:

  def run =
    for
      _ <- section("clock")
      now <- Clock.currentDateTime // not java.time.Instant.now: TestClock can replace this
      _ <- ZIO.succeed(println(s"  today is ${now.toLocalDate}"))

      _ <- section("logging")
      _ <- ZIO.logInfo("a log line")
      _ <- ZIO.logAnnotate("user", "ani")(ZIO.logInfo("a log line with user=ani attached"))
    yield ()
