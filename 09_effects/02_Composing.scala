// Composing effects: map, flatMap, zip, tap, foreach, when, iterate.
// Run: scala-cli run . -M effects.composing.Main
package effects.composing

import zio.*

/** Prints a section header (as an effect, so it fits in a for-comprehension). */
def section(title: String): UIO[Unit] =
  ZIO.succeed(println(s"\n── $title ${"─" * (60 - title.length).max(0)}"))

def show(label: String, value: Any): UIO[Unit] =
  ZIO.succeed(println(s"  $label: $value"))

object Main extends ZIOAppDefault:

  def run =
    for
      _ <- section("map / flatMap")
      upper  <- ZIO.succeed("zio").map(_.toUpperCase)                     // transform the value
      length <- ZIO.succeed("hello").flatMap(s => ZIO.succeed(s.length)) // next effect uses the value
      _ <- show("map", upper)
      _ <- show("flatMap", length)

      _ <- section("zip / zipWith")
      pair <- ZIO.succeed(1).zip(ZIO.succeed("one"))
      sum  <- ZIO.succeed(1).zipWith(ZIO.succeed(2))(_ + _)
      _ <- show("zip", pair)
      _ <- show("zipWith", sum)

      _ <- section("as / tap")
      done <- ZIO.succeed(99).as("done")                           // replace the value
      kept <- ZIO.succeed(7).tap(n => show("tap saw", n))           // side effect, keep the value
      _ <- show("as", done)
      _ <- show("after tap", kept)

      _ <- section("foreach / collectAll")
      squares <- ZIO.foreach(List(1, 2, 3))(n => ZIO.succeed(n * n)) // an effect per element
      letters <- ZIO.collectAll(List(ZIO.succeed("a"), ZIO.succeed("b")))
      _ <- show("foreach", squares)
      _ <- show("collectAll", letters)

      _ <- section("when / unless (the result is an Option)")
      big   <- ZIO.when(squares.sum > 10)(ZIO.succeed("big sum"))
      never <- ZIO.unless(true)(ZIO.succeed("never"))
      _ <- show("when", big)
      _ <- show("unless", never)

      _ <- section("iterate: a functional loop")
      power <- ZIO.iterate(1)(_ < 100)(n => ZIO.succeed(n * 2))
      _ <- show("first power of 2 >= 100", power)
    yield ()
