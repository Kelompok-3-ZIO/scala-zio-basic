// for-comprehensions are sugar for flatMap / map / withFilter.
// They work on any type with those methods: List, Option, Either, ZIO...
// Run: scala-cli run . -M collections.forcomprehensions.run
package collections.forcomprehensions

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("on lists")
  val combos = for
    x <- List(1, 2, 3)
    y <- List("a", "b")
    if x != 2
  yield s"$x$y"
  println(combos) // List(1a, 1b, 3a, 3b)

  section("the same thing, written by hand")
  val byHand = List(1, 2, 3)
    .withFilter(_ != 2)
    .flatMap(x => List("a", "b").map(y => s"$x$y"))
  println(byHand == combos) // true

  section("on Option: stops at the first None")
  val total = for
    a <- Some(1)
    b <- Some(2)
  yield a + b
  println(total) // Some(3)

  val missing = for
    a <- Some(1)
    b <- Option.empty[Int]
  yield a + b
  println(missing) // None
