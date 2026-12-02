// val (immutable), var (mutable) and lazy val (computed on first use).
// Run: scala-cli run . -M basics.variables.run
package basics.variables

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("val: cannot be reassigned")
  val name: String = "Scala" // type written explicitly
  val year = 2004            // type inferred: Int
  // name = "Java"           // ✗ compile error: reassignment to val
  println(s"$name $year")

  section("var: can be reassigned")
  var counter = 0
  counter += 1
  counter += 1
  println(s"counter = $counter") // 2

  section("lazy val: computed the first time it is used, then cached")
  lazy val answer =
    println("  (computing answer...)")
    42
  println("answer is defined, but not computed yet")
  println(s"answer = $answer") // "(computing answer...)" is printed first
  println(s"answer = $answer") // cached: computed only once
