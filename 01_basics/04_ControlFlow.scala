// if / match / blocks are EXPRESSIONS (they return a value), plus loops.
// Run: scala-cli run . -M basics.controlflow.run
package basics.controlflow

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** `if` returns a value, so there is no need for a ternary operator. */
def parity(n: Int): String =
  if n % 2 == 0 then "even" else "odd"

/** `match` returns a value too. Cases are tried from top to bottom. */
def size(n: Int): String = n match
  case 0              => "zero"
  case 1 | 2 | 3      => "small"  // several values in one case
  case x if x < 10    => "medium" // guard: an extra condition
  case _              => "large"  // _ matches anything (the default)

@main def run(): Unit =
  section("if / match")
  println(s"7 is ${parity(7)} and ${size(7)}")
  println(s"2 is ${parity(2)} and ${size(2)}")

  section("a block's value is its last expression")
  val total =
    val a = 10
    val b = 20
    a + b
  println(total) // 30

  section("for loops")
  for i <- 1 to 3 do print(s"$i ")         // 1 2 3   (to: inclusive)
  println()
  for i <- 0 until 3 do print(s"$i ")      // 0 1 2   (until: excludes the end)
  println()
  for i <- 10 to 0 by -5 do print(s"$i ")  // 10 5 0  (by: step)
  println()

  section("nested for with a guard")
  for
    i <- 1 to 3
    j <- 1 to 3
    if i != j
  do print(s"($i,$j) ")
  println()

  section("for / yield builds a collection")
  val squares = for i <- 1 to 5 yield i * i
  println(squares) // Vector(1, 4, 9, 16, 25)

  section("while (exists, but rarely needed in FP)")
  var k = 3
  while k > 0 do
    print(s"k=$k ")
    k -= 1
  println()
