// Case classes: immutable data with equality, toString, copy and pattern matching for free.
// Run: scala-cli run . -M oop.caseclasses.run
package oop.caseclasses

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

case class Point(x: Int, y: Int):
  /** Operators are ordinary methods with symbolic names. */
  def +(other: Point): Point = Point(x + other.x, y + other.y)

case class Address(city: String)
case class Person(name: String, age: Int, address: Address)

@main def run(): Unit =
  section("equality by value")
  val p1 = Point(1, 2)
  val p2 = Point(1, 2)
  println(p1 == p2) // true: compares the fields, not the references
  println(p1 + p2)  // Point(2,4)

  section("copy: a changed version, the original stays the same")
  val ani   = Person("Ani", 20, Address("Depok"))
  val older = ani.copy(age = 21)
  val moved = ani.copy(address = ani.address.copy(city = "Jakarta")) // nested copy
  println(ani)
  println(older)
  println(moved)

  section("destructuring")
  ani match
    case Person(name, age, Address(city)) => println(s"$name ($age) lives in $city")

  section("converting to and from tuples")
  println((Point.apply).tupled((5, 6))) // tuple -> Point(5,6)
  println(Tuple.fromProductTyped(p1)) // Point -> (1,2)
