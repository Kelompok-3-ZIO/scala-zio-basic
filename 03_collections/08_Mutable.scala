// Mutable collections: for local, performance-sensitive code.
// Run: scala-cli run . -M collections.mutable.run
package collections.mutable

import scala.collection.mutable.{ArrayBuffer, ListBuffer}
import scala.collection.mutable.Map as MutableMap

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("ListBuffer")
  val buffer = ListBuffer(1, 2)
  buffer += 3
  buffer ++= List(4, 5)
  buffer -= 1
  println(buffer)        // ListBuffer(2, 3, 4, 5)
  println(buffer.toList) // back to an immutable List

  section("ArrayBuffer")
  val letters = ArrayBuffer("a")
  letters.append("b")
  letters(0) = "A"
  println(letters) // ArrayBuffer(A, b)

  section("mutable Map")
  val scores = MutableMap("x" -> 1)
  scores("y") = 2
  scores.update("x", 10)
  println(scores.toMap) // immutable copy

  section("Array (always mutable)")
  val array = Array(3, 1, 2)
  array(0) = 9
  println(array.sorted.mkString(",")) // 1,2,9
