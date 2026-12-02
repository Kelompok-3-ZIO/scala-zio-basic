// Creating ZIO effects.
// Run: scala-cli run . -M effects.creating.Main
//
// ZIO[R, E, A] is a DESCRIPTION of a program. Nothing runs until the runtime executes it.
//   R = what it needs (services, see 10_layers)
//   E = how it can fail (a typed error)
//   A = what it produces on success
//
// Aliases you will see everywhere:
//   UIO[A]     = ZIO[Any, Nothing, A]     cannot fail
//   IO[E, A]   = ZIO[Any, E, A]
//   Task[A]    = ZIO[Any, Throwable, A]   may throw (wrapping Java / legacy code)
//   URIO[R, A] = ZIO[R, Nothing, A]
//   RIO[R, A]  = ZIO[R, Throwable, A]
package effects.creating

import zio.*

import java.io.IOException
import scala.util.Try

/** Prints a section header (as an effect, so it fits in a for-comprehension). */
def section(title: String): UIO[Unit] =
  ZIO.succeed(println(s"\n── $title ${"─" * (60 - title.length).max(0)}"))

val pure: UIO[Int]                       = ZIO.succeed(42)          // a value
val failed: IO[String, Nothing]          = ZIO.fail("boom")         // a typed failure
val risky: Task[Int]                     = ZIO.attempt("42".toInt)  // exceptions become Throwable failures
val fromOption: IO[Option[Nothing], Int] = ZIO.fromOption(Some(1))  // None becomes a failure
val fromEither: IO[String, Int]          = ZIO.fromEither(Right(2)) // Left becomes a failure
val fromTry: Task[Int]                   = ZIO.fromTry(Try(10 / 2))
val printing: IO[IOException, Unit]      = Console.printLine("  printed by Console")

object Main extends ZIOAppDefault:

  def run =
    for
      _ <- section("running effects inside a for-comprehension")
      a <- pure
      b <- risky
      c <- fromOption
      d <- fromEither
      e <- fromTry
      _ <- Console.printLine(s"  $a $b $c $d $e")

      _ <- section("effects are values: running one twice runs it twice")
      _ <- printing *> printing // `*>`: run the left, then the right, keep the right result

      _ <- section("a failed effect, turned into a value with .either")
      result <- failed.either
      _ <- Console.printLine(s"  $result") // Left(boom)
    yield ()
