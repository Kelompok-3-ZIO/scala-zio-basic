// `derives` (the compiler writes an instance for you) and Conversion (use sparingly!).
// Run: scala-cli run . -M givens.derivation.run
package givens.derivation

import scala.language.implicitConversions // required to USE a Conversion

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** `derives CanEqual` generates a given automatically.
  * Libraries use the same mechanism, e.g. `derives Schema` in zio-schema.
  */
case class Point(x: Int, y: Int) derives CanEqual

case class Meters(value: Double)

/** Lets a Double be used where Meters is expected. */
given Conversion[Double, Meters] = Meters(_)

def walk(distance: Meters): String = s"walked ${distance.value} m"

@main def run(): Unit =
  section("derives")
  println(Point(1, 2) == Point(1, 2))

  section("Conversion")
  println(walk(5.0)) // the Double is converted to Meters
