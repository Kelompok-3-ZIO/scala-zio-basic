// `obj(i)` calls obj.apply(i); `obj(i) = v` calls obj.update(i, v).
// Run: scala-cli run . -M extras.applyupdate.run
package extras.applyupdate

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

class Grid(width: Int, height: Int):
  private val cells = Array.fill(width * height)('.')

  def apply(x: Int, y: Int): Char = cells(y * width + x)

  def update(x: Int, y: Int, c: Char): Unit = cells(y * width + x) = c

  override def toString: String = cells.grouped(width).map(_.mkString).mkString("\n")

@main def run(): Unit =
  section("apply / update")
  val grid = Grid(4, 2)
  grid(1, 0) = '#' // update
  grid(3, 1) = '@'
  println(grid)
  println(s"grid(1, 0) = ${grid(1, 0)}") // apply
