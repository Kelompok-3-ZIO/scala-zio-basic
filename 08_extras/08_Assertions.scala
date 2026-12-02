// assert, require, ??? and a seeded Random.
// Run: scala-cli run . -M extras.assertions.run
package extras.assertions

import scala.util.Random

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** `???` has type Nothing and throws NotImplementedError: a placeholder for unfinished code. */
def notWrittenYet(): Int = ???

@main def run(): Unit =
  section("assert: for things that must be true inside your code")
  assert(1 + 1 == 2, "math is broken")
  println("assert passed")

  section("require: for checking arguments")
  try require(-1 > 0, "must be positive")
  catch case e: IllegalArgumentException => println(s"require failed: ${e.getMessage}")

  section("???")
  try notWrittenYet()
  catch case _: NotImplementedError => println("??? threw NotImplementedError")

  section("Random with a seed (same numbers every run)")
  val random = Random(seed = 42)
  println(List.fill(5)(random.nextInt(100)))
