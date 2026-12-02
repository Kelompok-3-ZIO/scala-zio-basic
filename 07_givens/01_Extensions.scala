// Extension methods: add methods to types you don't own.
// Run: scala-cli run . -M givens.extensions.run
package givens.extensions

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

extension (n: Int)
  def isEven: Boolean = n % 2 == 0
  def squared: Int    = n * n
  def times(action: => Unit): Unit = (1 to n).foreach(_ => action)

extension (text: String)
  def shout: String = text.toUpperCase + "!"
  def words: List[String] = text.split("\\s+").toList

/** A generic extension: works on any List[A]. */
extension [A](list: List[A])
  def second: Option[A] = list.drop(1).headOption

@main def run(): Unit =
  section("on Int")
  println(4.isEven)  // true
  println(7.squared) // 49
  3.times(print("hi "))
  println()

  section("on String")
  println("hello world".shout) // HELLO WORLD!
  println("a b  c".words)      // List(a, b, c)

  section("generic")
  println(List(1, 2, 3).second) // Some(2)
