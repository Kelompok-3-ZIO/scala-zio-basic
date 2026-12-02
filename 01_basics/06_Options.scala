// Option: a value that may be missing. Use it instead of null.
// Run: scala-cli run . -M basics.options.run
package basics.options

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** A lookup that may find nothing, so it returns Option instead of null. */
def findAge(name: String): Option[Int] =
  Map("ani" -> 20, "budi" -> 22).get(name)

@main def run(): Unit =
  val some: Option[Int] = Some(5)
  val none: Option[Int] = None

  section("Some and None")
  println(findAge("ani"))  // Some(20)
  println(findAge("zed"))  // None

  section("working with the value inside")
  println(some.map(_ * 2))                    // Some(10)
  println(none.map(_ * 2))                    // None: map does nothing
  println(none.getOrElse(0))                  // 0: a default
  println(some.fold("empty")(n => s"got $n")) // got 5
  println(some.filter(_ > 10))                // None
  println(none.orElse(Some(-1)))              // Some(-1): a fallback Option

  section("matching on an Option")
  findAge("budi") match
    case Some(age) => println(s"budi is $age")
    case None      => println("unknown")

  section("wrapping Java values that may be null")
  println(Option(null))    // None
  println(Option("hello")) // Some(hello)
