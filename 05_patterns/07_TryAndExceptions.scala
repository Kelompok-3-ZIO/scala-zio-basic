// Try wraps code that may THROW (often Java APIs) into Success / Failure.
// Run: scala-cli run . -M patterns.tryexceptions.run
package patterns.tryexceptions

import scala.util.{Failure, Success, Try}

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Dividing by zero throws; Try turns that into a Failure value. */
def divide(a: Int, b: Int): Try[Int] = Try(a / b)

@main def run(): Unit =
  section("Try")
  println(divide(10, 2)) // Success(5)
  println(divide(1, 0))  // Failure(java.lang.ArithmeticException: / by zero)

  section("matching on Try")
  divide(1, 0) match
    case Success(value) => println(s"  result $value")
    case Failure(error) => println(s"  failed: ${error.getMessage}")

  section("converting Try")
  println(divide(1, 0).getOrElse(-1)) // -1
  println(divide(8, 2).toOption)      // Some(4)
  println(divide(1, 0).toEither.isLeft) // true

  section("classic try / catch / finally (also an expression)")
  val parsed =
    try "12x".toInt
    catch
      case e: NumberFormatException =>
        println(s"  caught: ${e.getMessage}")
        0
    finally println("  finally always runs")
  println(s"parsed = $parsed")
