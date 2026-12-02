// By-name parameters (`=> A`): evaluated when USED, not when passed.
// Run: scala-cli run . -M functions.byname.run
package functions.byname

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** `body` runs once per loop. This is how you write your own control structures. */
def repeat(times: Int)(body: => Unit): Unit =
  for _ <- 1 to times do body

/** The fallback is only evaluated when it is needed (like the right side of `&&`). */
def orElse[A](value: Option[A], fallback: => A): A = value match
  case Some(v) => v
  case None    => fallback

/** Prints when it runs, so we can see whether a by-name argument was evaluated. */
def noisyZero(label: String): Int =
  println(s"  evaluated: $label")
  0

@main def run(): Unit =
  section("a custom loop")
  repeat(2)(println("  hello"))
  repeat(2):                // fewer braces: the block is the last argument
    println("  block")

  section("lazy fallback")
  println(orElse(Some(1), noisyZero("first")))  // 1, nothing evaluated
  println(orElse(None, noisyZero("second")))    // evaluated, then 0
