// enum: a type with a FIXED set of cases. Cases can carry data (an ADT, "algebraic data type").
// Run: scala-cli run . -M patterns.enums.run
package patterns.enums

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Simple enum, like a Java enum. */
enum Color:
  case Red, Green, Blue

/** Enum with constructor parameters and a method. */
enum Planet(val mass: Double, val radius: Double):
  case Earth extends Planet(5.97e24, 6.37e6)
  case Mars  extends Planet(6.42e23, 3.39e6)

  def gravity: Double = 6.67e-11 * mass / (radius * radius)

/** ADT enum: every case carries different data (a "sum type"). */
enum Shape:
  case Circle(radius: Double)
  case Rectangle(width: Double, height: Double)
  case Triangle(a: Double, b: Double, c: Double)

/** Generic enum: this is basically how Option is defined. */
enum Maybe[+A]:
  case Just(value: A)
  case Empty

/** Exhaustive match: remove a case and the compiler warns you. */
def area(shape: Shape): Double = shape match
  case Shape.Circle(r)         => math.Pi * r * r
  case Shape.Rectangle(w, h)   => w * h
  case Shape.Triangle(a, b, c) =>
    val s = (a + b + c) / 2
    math.sqrt(s * (s - a) * (s - b) * (s - c))

@main def run(): Unit =
  section("simple enum")
  println(Color.values.toList)  // List(Red, Green, Blue)
  println(Color.valueOf("Red")) // from a String
  println(Color.Blue.ordinal)   // 2
  println(Color.fromOrdinal(1)) // Green

  section("enum with parameters")
  println(f"Earth gravity = ${Planet.Earth.gravity}%.2f")
  println(f"Mars gravity  = ${Planet.Mars.gravity}%.2f")

  section("ADT enum + exhaustive match")
  val shapes = List(Shape.Circle(1), Shape.Rectangle(2, 3), Shape.Triangle(3, 4, 5))
  for shape <- shapes do
    println(f"  $shape%-30s area = ${area(shape)}%.2f")

  section("generic enum")
  println(List(Maybe.Just(1), Maybe.Empty))
