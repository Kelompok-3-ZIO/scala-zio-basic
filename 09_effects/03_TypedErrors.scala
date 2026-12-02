// Typed errors: the error type E says exactly what can go wrong, and you handle it like data.
// Run: scala-cli run . -M effects.errors.Main
package effects.errors

import zio.*

/** Prints a section header (as an effect, so it fits in a for-comprehension). */
def section(title: String): UIO[Unit] =
  ZIO.succeed(println(s"\n── $title ${"─" * (60 - title.length).max(0)}"))

def show(label: String, value: Any): UIO[Unit] =
  ZIO.succeed(println(s"  $label: $value"))

/** The error ADT: every expected failure, as a value. */
enum AppError:
  case NotFound(id: Int)
  case Invalid(reason: String)

/** Can fail in two typed ways. */
def findUser(id: Int): IO[AppError, String] =
  if id < 0 then ZIO.fail(AppError.Invalid(s"negative id $id"))
  else if id > 2 then ZIO.fail(AppError.NotFound(id))
  else ZIO.succeed(List("ani", "budi", "cici")(id))

object Main extends ZIOAppDefault:

  def run =
    for
      _ <- section("recovering")
      a <- findUser(9).catchAll(error => ZIO.succeed(s"recovered from $error")) // handle every error
      b <- findUser(9).catchSome { case AppError.NotFound(_) => ZIO.succeed("guest") }
             .orElseSucceed("other")                                       // handle some errors
      c <- findUser(-1).orElse(ZIO.succeed("fallback user"))                // try another effect
      _ <- show("catchAll", a)
      _ <- show("catchSome", b)
      _ <- show("orElse", c)

      _ <- section("turning errors into values")
      d <- findUser(9).fold(error => s"failed: $error", user => s"ok: $user")
      e <- findUser(9).either // IO[E, A] -> UIO[Either[E, A]]
      f <- findUser(9).option // error -> None
      _ <- show("fold", d)
      _ <- show("either", e)
      _ <- show("option", f)

      _ <- section("changing and observing errors")
      g <- findUser(1).mapError(_.toString).merge // change the error type; merge: E and A are both String now
      _ <- findUser(9).tapError(error => show("tapError saw", error)).ignore // ignore: discard the result
      _ <- show("mapError + merge", g)

      _ <- section("retry")
      attempts <- Ref.make(0)
      flaky = attempts.updateAndGet(_ + 1).flatMap: n =>
                if n < 3 then ZIO.fail(s"try $n failed") else ZIO.succeed(s"ok on try $n")
      r <- flaky.retry(Schedule.recurs(5)).orElseSucceed("gave up")
      _ <- show("retry", r)
    yield ()
