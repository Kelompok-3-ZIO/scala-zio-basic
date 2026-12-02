// Custom extractors (unapply) and regular expressions as patterns.
// Run: scala-cli run . -M patterns.extractors.run
package patterns.extractors

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** `unapply` makes an object usable as a pattern. Some = it matches, None = it does not. */
object Even:
  def unapply(n: Int): Option[Int] = if n % 2 == 0 then Some(n / 2) else None

/** Boolean extractor: matches or not, extracts nothing. */
object Blank:
  def unapply(text: String): Boolean = text.trim.isEmpty

/** `unapplySeq` extracts any number of values. */
object Words:
  def unapplySeq(text: String): Option[Seq[String]] = Some(text.trim.split("\\s+").toSeq)

/** A regex as a pattern: each group becomes a variable. */
val DateRegex = """(\d{4})-(\d{2})-(\d{2})""".r

@main def run(): Unit =
  section("unapply")
  for n <- List(4, 7) do
    n match
      case Even(half) => println(s"  $n is even, half = $half")
      case _          => println(s"  $n is odd")

  section("boolean extractor")
  "   " match
    case Blank() => println("  blank!")
    case _       => println("  has text")

  section("unapplySeq")
  "functional programming in scala" match
    case Words(first, rest*) => println(s"  first=$first rest=$rest")

  section("regex")
  "2026-12-02" match
    case DateRegex(year, month, day) => println(s"  year=$year month=$month day=$day")
    case _                           => println("  not a date")
