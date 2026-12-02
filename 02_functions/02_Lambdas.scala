// Function values (lambdas): functions you can store, pass and return.
// Run: scala-cli run . -M functions.lambdas.run
package functions.lambdas

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** A function value of type `Int => Int`. */
val square: Int => Int = n => n * n

/** Two parameters: type `(Int, Int) => Int`. */
val multiply: (Int, Int) => Int = (a, b) => a * b

/** Placeholder syntax: each `_` is the next parameter. Same as (a, b) => a + b. */
val plus: (Int, Int) => Int = _ + _

/** Scala 3 polymorphic function: a function VALUE that is itself generic. */
val same: [A] => A => A = [A] => (a: A) => a

@main def run(): Unit =
  section("calling function values")
  println(square(9))      // 81
  println(multiply(3, 4)) // 12
  println(plus(1, 1))     // 2
  println(same(true))     // true

  section("passing a lambda to a method")
  println(List(1, 2, 3).map(n => n + 1)) // List(2, 3, 4)
  println(List(1, 2, 3).map(_ + 1))      // same thing, shorter

  section("fewer braces: `:` then an indented lambda")
  val result = List(1, 2, 3).map: n =>
    val doubled = n * 2
    doubled + 1
  println(result) // List(3, 5, 7)

  section("a lambda that takes a tuple can unpack it")
  val pairs = List(("a", 1), ("b", 2))
  println(pairs.map((letter, number) => s"$letter=$number")) // List(a=1, b=2)
