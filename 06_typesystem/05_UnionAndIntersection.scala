// Scala 3 union types (A | B), intersection types (A & B) and literal types.
// Run: scala-cli run . -M typesystem.unions.run
package typesystem.unions

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Union: the value is an Int OR a String OR a Boolean. Match to find out which. */
def show(value: Int | String | Boolean): String = value match
  case i: Int     => s"int $i"
  case s: String  => s"string '$s'"
  case b: Boolean => s"bool $b"

trait HasName:
  def name: String

trait HasAge:
  def age: Int

/** Intersection: the value is BOTH. ZIO uses this for environments, e.g. `UserRepo & Database`. */
def introduce(person: HasName & HasAge): String = s"${person.name} is ${person.age}"

object Ani extends HasName, HasAge:
  val name = "Ani"
  val age  = 20

/** Literal type: only these exact values are allowed. */
type HttpMethod = "GET" | "POST"
def call(method: HttpMethod): String = s"calling with $method"

@main def run(): Unit =
  section("union")
  println(show(1))
  println(show("a"))
  println(show(true))

  section("intersection")
  println(introduce(Ani))

  section("literal types")
  println(call("GET"))
  // call("DELETE") // ✗ does not compile
