// `export` forwards selected members of a field: composition with the convenience of inheritance.
// Run: scala-cli run . -M extras.exports.run
package extras.exports

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

class Printer:
  def print(text: String): String = s"printed: $text"
  def status: String = "ready"

class Office:
  private val printer = Printer()
  export printer.{print, status as printerStatus} // `as` renames

@main def run(): Unit =
  section("export")
  val office = Office()
  println(office.print("report"))
  println(office.printerStatus)
