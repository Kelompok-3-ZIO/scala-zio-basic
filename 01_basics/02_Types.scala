// The basic types, converting between them, the type hierarchy and equality.
// Run: scala-cli run . -M basics.types.run
package basics.types

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("basic types")
  val i: Int     = 42
  val l: Long    = 42L
  val d: Double  = 3.14
  val f: Float   = 3.14f
  val b: Boolean = true
  val c: Char    = 'A'
  val s: String  = "text"
  val u: Unit    = () // "no meaningful value", like void in Java
  println(s"$i $l $d $f $b $c $s $u")

  section("big and exact numbers")
  val big = BigInt(2).pow(100)
  val exact = BigDecimal("0.1") + BigDecimal("0.2")
  println(s"2^100 = $big")
  println(s"BigDecimal 0.1 + 0.2 = $exact")
  println(s"Double     0.1 + 0.2 = ${0.1 + 0.2}") // floating point rounding

  section("conversions")
  println(i.toDouble)         // 42.0
  println(d.toInt)            // 3 (cuts off the decimals)
  println("123".toInt)        // 123
  println("abc".toIntOption)  // None: safe version, no exception
  println(c.toInt)            // 65
  println(65.toChar)          // A

  section("type hierarchy")
  // Any is the top type. Below it: AnyVal (Int, Double, ...) and AnyRef (String, classes...).
  // Nothing is the bottom type: a subtype of every type.
  val anything: Any = if b then 1 else "one"
  println(s"anything = $anything")

  section("equality")
  val x = String("hi") // two different objects...
  val y = String("hi")
  println(x == y) // true:  == compares values (calls equals)
  println(x eq y) // false: eq compares references (same object?)
