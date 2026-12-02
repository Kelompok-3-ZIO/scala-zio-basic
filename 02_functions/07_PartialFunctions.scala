// PartialFunction: a function defined only for some inputs.
// Run: scala-cli run . -M functions.partial.run
package functions.partial

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Defined only for even numbers. */
val half: PartialFunction[Int, Int] =
  case n if n % 2 == 0 => n / 2

@main def run(): Unit =
  section("checking and calling")
  println(half.isDefinedAt(3)) // false
  println(half(4))             // 2

  section("collect = filter + map in one step")
  println(List(1, 2, 3, 4).collect(half)) // List(1, 2)

  section("lift: turn it into a total function returning Option")
  val safeHalf: Int => Option[Int] = half.lift
  println(safeHalf(3)) // None
  println(safeHalf(8)) // Some(4)
