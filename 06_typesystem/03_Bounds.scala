// Type bounds: limits on what a type parameter can be.
// Run: scala-cli run . -M typesystem.bounds.run
package typesystem.bounds

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

class Animal(val name: String):
  override def toString = s"Animal($name)"

class Cat(name: String) extends Animal(name):
  override def toString = s"Cat($name)"

/** Upper bound `A <: Animal`: A must be Animal or a subtype, so `.name` is available. */
def longestName[A <: Animal](animals: List[A]): A = animals.maxBy(_.name.length)

/** Lower bound `B >: A`: you may add a SUPERtype; the result widens to List[B]. */
def prependTo[A, B >: A](list: List[A], item: B): List[B] = item :: list

@main def run(): Unit =
  section("upper bound")
  val winner: Cat = longestName(List(Cat("Tom"), Cat("Garfield"))) // still a Cat
  println(winner)

  section("lower bound")
  val mixed: List[Animal] = prependTo(List(Cat("Tom")), Animal("Generic"))
  println(mixed)
