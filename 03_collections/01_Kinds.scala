// The main collection types. They are IMMUTABLE by default: a "change" returns a new collection.
// Run: scala-cli run . -M collections.kinds.run
package collections.kinds

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("creating collections")
  val list   = List(1, 2, 3)           // linked list: fast at the front
  val vector = Vector(1, 2, 3)         // fast everywhere: good default for indexing
  val set    = Set(1, 2, 2, 3)         // no duplicates
  val map    = Map("a" -> 1, "b" -> 2) // key -> value
  val range  = 1 to 5                  // the numbers 1..5, computed on demand
  val array  = Array(1, 2, 3)          // Java array: MUTABLE and fixed size
  println(list)
  println(vector)
  println(set)   // Set(1, 2, 3)
  println(map)
  println(range)
  println(array.mkString("Array(", ", ", ")")) // arrays don't print nicely by themselves

  section("empty collections")
  println(List.empty[Int])
  println(Nil) // the empty List
  println(Map.empty[String, Int])

  section("building from a function")
  println(List.fill(3)("x"))           // List(x, x, x)
  println(List.tabulate(4)(i => i * i)) // List(0, 1, 4, 9)
