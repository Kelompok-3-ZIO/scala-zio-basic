// Every kind of pattern in one match.
// Run: scala-cli run . -M patterns.forms.run
package patterns.forms

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

case class Circle(radius: Double)

def describe(x: Any): String = x match
  case 0                         => "literal zero"
  case 1 | 2 | 3                 => "one, two or three (alternatives)"
  case n: Int if n < 0           => s"negative int $n (type pattern + guard)"
  case n: Int                    => s"int $n (type pattern)"
  case s: String if s.isEmpty    => "empty string"
  case s: String                 => s"string of length ${s.length}"
  case (a, b)                    => s"pair of $a and $b (tuple pattern)"
  case Nil                       => "empty list"
  case List(single)              => s"list with one element $single"
  case List(first, _*)           => s"list starting with $first (_* = the rest)"
  case c @ Circle(r) if r > 10   => s"big circle $c (@ names the whole value)"
  case Circle(_)                 => "a circle (_ ignores a field)"
  case Some(inner)               => s"Some containing: ${describe(inner)} (nested)"
  case None                      => "None"
  case _                         => s"something else: $x"

@main def run(): Unit =
  section("pattern forms")
  val samples = List[Any](0, 2, -5, 42, "", "hey", (1, "a"), Nil, List(7), List(1, 2, 3),
    Circle(20), Circle(1), Some(Some(3)), None, 3.14)
  for sample <- samples do
    println(f"  ${sample.toString}%-16s -> ${describe(sample)}")
