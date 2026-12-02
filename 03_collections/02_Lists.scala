// List: adding elements, reading parts, and matching on its shape.
// Run: scala-cli run . -M collections.lists.run
package collections.lists

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** A list is either empty (Nil) or a head followed by a tail (head :: tail). */
def describe(list: List[Int]): String = list match
  case Nil               => "empty"
  case only :: Nil       => s"one element: $only"
  case first :: second :: _ => s"starts with $first, $second"

@main def run(): Unit =
  val xs = List(2, 3)

  section("adding")
  println(1 :: xs)          // List(1, 2, 3)   prepend (cheap)
  println(0 +: xs)          // List(0, 2, 3)   prepend
  println(xs :+ 4)          // List(2, 3, 4)   append (slower for long lists)
  println(xs ++ List(9, 9)) // List(2, 3, 9, 9) concatenate

  section("reading parts")
  println(xs.head)     // 2
  println(xs.tail)     // List(3)
  println(xs.last)     // 3
  println(xs(1))       // 3 (by index)
  println(xs.isEmpty)  // false
  println(List.empty[Int].headOption) // None: safe version of head

  section("pattern matching on a list")
  println(describe(Nil))
  println(describe(List(7)))
  println(describe(List(1, 2, 3)))
