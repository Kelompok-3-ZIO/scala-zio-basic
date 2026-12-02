// Variance: if Cat is an Animal, is a Thing[Cat] a Thing[Animal]?
//   +A covariant     -> yes (types that only PRODUCE A, e.g. List, Option)
//   -A contravariant -> the other way round (types that only CONSUME A)
//    A invariant     -> no relation (anything mutable)
// Run: scala-cli run . -M typesystem.variance.run
package typesystem.variance

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

class Animal(val name: String):
  override def toString = s"Animal($name)"

class Cat(name: String) extends Animal(name):
  override def toString = s"Cat($name)"

/** Covariant: it only gives As out. */
trait Producer[+A]:
  def produce: A

/** Contravariant: it only takes As in. */
trait Consumer[-A]:
  def consume(a: A): String

class CatShelter extends Producer[Cat]:
  def produce = Cat("Tom")

class Vet extends Consumer[Animal]:
  def consume(a: Animal) = s"treated ${a.name}"

/** Invariant: Cell[Cat] and Cell[Animal] are unrelated. */
final class Cell[A](var value: A)

@main def run(): Unit =
  section("covariance (+A)")
  val cats: Producer[Cat] = CatShelter()
  val animals: Producer[Animal] = cats // OK: a producer of cats produces animals
  println(animals.produce)
  val catList: List[Cat] = List(Cat("A"))
  val animalList: List[Animal] = catList // List is covariant too
  println(animalList)

  section("contravariance (-A)")
  val vet: Consumer[Animal] = Vet()
  val catVet: Consumer[Cat] = vet // OK: whoever treats any animal can treat a cat
  println(catVet.consume(Cat("Tom")))

  section("invariance")
  // val cell: Cell[Animal] = Cell[Cat](Cat("x")) // ✗ does not compile
  println("Cell[Cat] cannot be used as Cell[Animal]")
