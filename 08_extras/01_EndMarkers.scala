// Scala 3 indentation syntax and optional `end` markers.
// Run: scala-cli run . -M extras.endmarkers.run
package extras.endmarkers

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Indentation instead of braces: `if … then … else`, `while … do`, `match` + `case`. */
def sign(n: Int): String =
  if n > 0 then
    "positive"
  else
    "not positive"
end sign // optional; helpful when a definition is long

/** `end` must line up with the keyword it closes. */
def classify(numbers: List[Int]): String =
  val total = numbers.sum
  if total > 0 then
    "positive"
  else if total < 0 then
    "negative"
  else
    "zero"
  end if
end classify

@main def run(): Unit =
  section("indentation and end markers")
  println(sign(1))
  println(classify(List(1, -5)))
