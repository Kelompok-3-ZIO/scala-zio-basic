// Currying (several parameter lists) and partial application.
// Run: scala-cli run . -M functions.currying.run
package functions.currying

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

def add(a: Int, b: Int): Int = a + b

/** Two parameter lists. `addCurried(1)` is a function still waiting for `b`. */
def addCurried(a: Int)(b: Int): Int = a + b

val multiply: (Int, Int) => Int = (a, b) => a * b

@main def run(): Unit =
  section("fixing the first parameter list")
  val add10: Int => Int = addCurried(10)
  println(add10(5))                  // 15
  println(List(1, 2, 3).map(add10)) // List(11, 12, 13)

  section("partial application with _")
  val addFive = add(5, _) // the _ is the missing argument
  println(addFive(1))     // 6

  section("turning a 2-argument function into a curried one")
  val curried = multiply.curried // (Int, Int) => Int  becomes  Int => Int => Int
  println(curried(3)(4))         // 12
