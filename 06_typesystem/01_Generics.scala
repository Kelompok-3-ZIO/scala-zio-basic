// Generics: classes and methods with type parameters.
// Run: scala-cli run . -M typesystem.generics.run
package typesystem.generics

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** A generic class: `A` is chosen by whoever creates the Box. */
final case class Box[A](value: A):
  /** Generic method inside a generic class: A stays, B is new. */
  def map[B](f: A => B): Box[B] = Box(f(value))

/** A generic method with two type parameters. */
def pairUp[A, B](a: A, b: B): (A, B) = (a, b)

@main def run(): Unit =
  section("generic class")
  val number: Box[Int] = Box(21)
  println(number.map(_ * 2))          // Box(42)
  println(Box("hi").map(_.length))    // Box(2): Box[String] became Box[Int]

  section("generic method")
  println(pairUp(1, "one"))           // (1,one)
  println(pairUp[String, Boolean]("x", true)) // type arguments written explicitly
