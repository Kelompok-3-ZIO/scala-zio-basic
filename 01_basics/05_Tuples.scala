// Tuples: a fixed number of values, each with its own type.
// Run: scala-cli run . -M basics.tuples.run
package basics.tuples

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("creating and reading")
  val pair: (String, Int) = ("Ani", 20)
  val triple = ("Budi", 21, true)
  println(pair._1)   // Ani  (fields are _1, _2, ...)
  println(pair._2)   // 20
  println(triple(2)) // true (Scala 3: index like a list, starting at 0)

  section("destructuring")
  val (who, age) = pair
  println(s"$who is $age")
  val (first, _, flag) = triple // _ ignores a value
  println(s"$first $flag")

  section("the arrow -> builds a pair")
  val entry = "key" -> "value" // same as ("key", "value")
  println(entry)

  section("Scala 3 tuple operations")
  println((1, "a") ++ (2.0, 'c')) // concatenation: (1,a,2.0,c)
  println(triple.size)            // 3
  println(triple.toList)          // List(Budi, 21, true)
