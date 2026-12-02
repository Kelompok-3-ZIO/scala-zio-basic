// Match types (a type computed from another type) and Nothing.
// Run: scala-cli run . -M typesystem.matchtypes.run
package typesystem.matchtypes

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Computed at compile time: the element type of X. */
type Elem[X] = X match
  case String    => Char
  case List[t]   => t
  case Option[t] => t

def firstElem[X](x: X): Elem[X] = x match
  case s: String    => s.charAt(0)
  case l: List[?]   => l.head
  case o: Option[?] => o.get

/** Nothing is a subtype of every type, so an expression of type Nothing (like a throw) fits anywhere. */
def fail(message: String): Nothing = throw IllegalStateException(message)

@main def run(): Unit =
  section("match types")
  val c: Char = firstElem("scala")  // the compiler knows this is a Char
  val i: Int  = firstElem(List(7, 8)) // ...and this is an Int
  println(s"$c $i")

  section("Nothing")
  val n: Int = if true then 1 else fail("never") // Nothing fits where Int is expected
  println(n)
  println(List())  // type List[Nothing]
  println(None)    // type Option[Nothing]
