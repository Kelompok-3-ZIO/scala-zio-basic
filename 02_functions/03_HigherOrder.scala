// Higher-order functions: functions that take or return functions.
// Run: scala-cli run . -M functions.higherorder.run
package functions.higherorder

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

val square: Int => Int = n => n * n

/** Takes a function as a parameter and calls it twice. */
def applyTwice(f: Int => Int, x: Int): Int = f(f(x))

/** Returns a function. The returned lambda remembers `factor` (a closure). */
def multiplier(factor: Int): Int => Int = n => n * factor

/** A normal method; it can still be passed where a function is expected. */
def shout(word: String): String = word.toUpperCase + "!"

@main def run(): Unit =
  section("functions as parameters")
  println(applyTwice(square, 3)) // (3²)² = 81
  println(applyTwice(_ + 10, 1)) // 21

  section("functions as return values")
  val triple = multiplier(3)
  println(triple(7)) // 21

  section("composition")
  val increment: Int => Int = _ + 1
  val incrementThenSquare = increment.andThen(square) // left to right
  val squareThenIncrement = increment.compose(square) // right to left
  println(incrementThenSquare(2)) // (2 + 1)² = 9
  println(squareThenIncrement(2)) // 2² + 1  = 5

  section("methods become functions automatically")
  println(List("hi", "bye").map(shout)) // List(HI!, BYE!)
