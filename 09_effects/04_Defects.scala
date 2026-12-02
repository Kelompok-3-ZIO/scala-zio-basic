// Defects: unexpected failures (bugs) that are NOT in the error type. And Exit, the result as a value.
// Run: scala-cli run . -M effects.defects.Main
package effects.defects

import zio.*

/** Prints a section header (as an effect, so it fits in a for-comprehension). */
def section(title: String): UIO[Unit] =
  ZIO.succeed(println(s"\n── $title ${"─" * (60 - title.length).max(0)}"))

def show(label: String, value: Any): UIO[Unit] =
  ZIO.succeed(println(s"  $label: $value"))

object Main extends ZIOAppDefault:

  def run =
    for
      _ <- section("orDie: 'this cannot fail, if it does it's a bug'")
      safe: UIO[Int] = ZIO.attempt("7".toInt).orDie // Throwable removed from the type
      n <- safe
      _ <- show("orDie", n)

      _ <- section("catching a defect (rare: mostly at the edges of the app)")
      caught <- ZIO.die(RuntimeException("bug!"))
                  .catchAllDefect(t => ZIO.succeed(s"caught defect ${t.getMessage}"))
      _ <- show("catchAllDefect", caught)

      _ <- section("refineToOrDie: keep one error type, the rest become defects")
      divided <- ZIO.attempt(1 / 0).refineToOrDie[ArithmeticException].either
      _ <- show("refineToOrDie", divided)

      _ <- section("exit: look at the outcome as a value")
      exit <- ZIO.fail("boom").exit
      _ <- exit match
             case Exit.Success(value) => show("success", value)
             case Exit.Failure(cause) => show("failure", cause.failureOption)
    yield ()
