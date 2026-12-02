// A recursive enum: a case can contain the enum itself, forming a tree.
// Run: scala-cli run . -M patterns.recursiveenum.run
package patterns.recursiveenum

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Any JSON value. Arr and Obj contain more Json values inside them. */
enum Json:
  case Num(value: Double)
  case Str(value: String)
  case Arr(items: List[Json])
  case Obj(fields: Map[String, Json])
  case Null

/** A recursive function follows the shape of the recursive type. */
def render(json: Json): String = json match
  case Json.Num(n)      => n.toString
  case Json.Str(s)      => s"\"$s\""
  case Json.Arr(items)  => items.map(render).mkString("[", ",", "]")
  case Json.Obj(fields) => fields.map((key, value) => s"\"$key\":${render(value)}").mkString("{", ",", "}")
  case Json.Null        => "null"

@main def run(): Unit =
  section("rendering a JSON tree")
  import Json.* // so we can write Obj(...) instead of Json.Obj(...)
  val student = Obj(Map(
    "name"   -> Str("Ani"),
    "scores" -> Arr(List(Num(90), Num(85))),
    "email"  -> Null
  ))
  println(render(student))
