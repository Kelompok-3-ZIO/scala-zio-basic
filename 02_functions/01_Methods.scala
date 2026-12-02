// Methods (def): parameters, default and named arguments, varargs, generics.
// Run: scala-cli run . -M functions.methods.run
package functions.methods

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** A normal method. The body after `=` is an expression, so no `return` is needed. */
def add(a: Int, b: Int): Int = a + b

/** Default values make arguments optional; callers can also name them. */
def greet(name: String, greeting: String = "Hello", punctuation: String = "!"): String =
  s"$greeting, $name$punctuation"

/** Varargs: `Int*` accepts any number of Ints, seen inside as a Seq[Int]. */
def sumAll(numbers: Int*): Int = numbers.sum

/** Generic method: works for any type A, chosen by the caller. */
def twice[A](value: A): (A, A) = (value, value)

/** A method that only does a side effect returns Unit. */
def log(message: String): Unit = println(s"  [log] $message")

/** A method can contain local helper methods. */
def describe(n: Int): String =
  def sign = if n < 0 then "negative" else "non-negative"
  def size = if n.abs > 100 then "big" else "small"
  s"$sign and $size"

@main def run(): Unit =
  section("calling methods")
  println(add(2, 3)) // 5
  log("side effect only")
  println(describe(-500))

  section("default and named arguments")
  println(greet("Ani"))                         // Hello, Ani!
  println(greet("Budi", punctuation = "?"))     // Hello, Budi?
  println(greet(greeting = "Hi", name = "Cici")) // order does not matter when named

  section("varargs")
  println(sumAll())        // 0
  println(sumAll(1, 2, 3)) // 6
  val numbers = List(4, 5, 6)
  println(sumAll(numbers*)) // `*` spreads a collection into varargs: 15

  section("generic method")
  println(twice("x")) // (x,x)
  println(twice(1))   // (1,1)
