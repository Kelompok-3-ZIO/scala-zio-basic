// Operators are just methods: symbolic names, unary operators, infix methods.
// Run: scala-cli run . -M extras.operators.run
package extras.operators

import scala.annotation.targetName

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

case class Vec(x: Double, y: Double):
  def +(other: Vec): Vec = Vec(x + other.x, y + other.y)
  def *(k: Double): Vec  = Vec(x * k, y * k)

  /** `unary_-` enables writing `-v`. */
  def unary_- : Vec = Vec(-x, -y)

  /** `infix` lets an alphabetic method be written as `a dot b`. */
  infix def dot(other: Vec): Double = x * other.x + y * other.y

  /** `@targetName` gives a symbolic method a readable name on the JVM. */
  @targetName("cross") def ><(other: Vec): Double = x * other.y - y * other.x

@main def run(): Unit =
  val a = Vec(1, 2)
  val b = Vec(3, 4)

  section("operators")
  println(a + b)    // Vec(4.0,6.0)
  println(a.+(b))   // exactly the same call
  println(a * 2)    // Vec(2.0,4.0)
  println(-a)       // Vec(-1.0,-2.0)
  println(a dot b)  // 11.0
  println(a >< b)   // -2.0
