// Monoid: an "empty" value plus a way to combine two values. Lets you fold anything.
// Run: scala-cli run . -M givens.monoid.run
package givens.monoid

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

trait Monoid[A]:
  def empty: A
  def combine(x: A, y: A): A

object Monoid:
  given Monoid[Int] with
    def empty = 0
    def combine(x: Int, y: Int) = x + y

  given Monoid[String] with
    def empty = ""
    def combine(x: String, y: String) = x + y

  /** Maps combine key by key, using the Monoid of the values. */
  given [K, V](using values: Monoid[V]): Monoid[Map[K, V]] with
    def empty = Map.empty

    def combine(a: Map[K, V], b: Map[K, V]) =
      b.foldLeft(a): (result, entry) =>
        val (key, value) = entry
        val merged = result.get(key).fold(value)(existing => values.combine(existing, value))
        result.updated(key, merged)

/** One function that works for every type with a Monoid. */
def combineAll[A](items: List[A])(using monoid: Monoid[A]): A =
  items.foldLeft(monoid.empty)(monoid.combine)

@main def run(): Unit =
  section("combineAll")
  println(combineAll(List(1, 2, 3, 4)))        // 10
  println(combineAll(List("fun", "ctional")))  // functional
  println(combineAll(List(Map("a" -> 1), Map("a" -> 2, "b" -> 5)))) // Map(a -> 3, b -> 5)
