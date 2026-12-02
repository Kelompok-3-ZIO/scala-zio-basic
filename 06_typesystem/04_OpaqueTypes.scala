// Type aliases (just another name) vs opaque types (a NEW type with zero runtime cost).
// Run: scala-cli run . -M typesystem.opaquetypes.run
package typesystem.opaquetypes

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Aliases: fully interchangeable with the original type. */
type UserId = Int
type Result[A] = Either[String, A]

/** Inside `Emails`, Email IS a String. Outside, it is a separate type,
  * so a plain String can never be passed where an Email is expected.
  */
object Emails:
  opaque type Email = String

  object Email:
    /** The only way to create an Email, and it validates. */
    def from(text: String): Option[Email] = Option.when(text.contains("@"))(text)

  extension (email: Email)
    def domain: String = email.dropWhile(_ != '@').drop(1)
    def value: String  = email

import Emails.*

@main def run(): Unit =
  section("aliases")
  val id: UserId = 42
  val plainInt: Int = id // no difference at all
  val result: Result[Int] = Right(plainInt)
  println(result)

  section("opaque type")
  val email = Email.from("ani@ui.ac.id")
  println(email.map(_.domain))     // Some(ui.ac.id)
  println(Email.from("no-at-sign")) // None
  // val bad: Email = "x@y"        // ✗ a String is not an Email here
