// object: singletons and companion objects (Scala's replacement for "static").
// Run: scala-cli run . -M oop.objects.run
package oop.objects

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** A singleton: exactly one instance, created the first time it is used. */
object IdGenerator:
  private var last = 0

  def next(): Int =
    last += 1
    last

/** The constructor is private: the only way in is through the companion object below. */
class Temperature private (val celsius: Double):
  def fahrenheit: Double = celsius * 9 / 5 + 32

/** A class and an object with the same name, in the same file, are COMPANIONS.
  * They can see each other's private members.
  */
object Temperature:
  /** `Temperature(30)` calls this apply method. */
  def apply(celsius: Double): Temperature = new Temperature(celsius) // `new` needed: private constructor

  /** A second, named factory method. */
  def fromFahrenheit(f: Double): Temperature = new Temperature((f - 32) * 5 / 9)

  val Freezing: Temperature = Temperature(0)

@main def run(): Unit =
  section("singleton object")
  println(IdGenerator.next()) // 1
  println(IdGenerator.next()) // 2

  section("companion object")
  println(Temperature(30).fahrenheit)            // 86.0
  println(Temperature.fromFahrenheit(212).celsius) // 100.0
  println(Temperature.Freezing.celsius)           // 0.0
