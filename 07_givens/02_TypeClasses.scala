// Type classes with given / using: "this type has this capability".
// This is how ZIO and zio-http find things like a JSON Schema[A] automatically.
// Run: scala-cli run . -M givens.typeclasses.run
package givens.typeclasses

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** The type class: "Show[A] knows how to turn an A into a nice string".
  * Unlike inheritance, you can give it to types you don't own (Int, List...).
  */
trait Show[A]:
  def show(a: A): String

  /** An extension inside the type class: `value.pretty` works when a Show is in scope. */
  extension (a: A) def pretty: String = show(a)

object Show:
  /** Lets you write `Show[Int]` to get the instance. */
  def apply[A](using instance: Show[A]): Show[A] = instance

  /** Instances in the companion object are found automatically, without an import. */
  given Show[Int] with
    def show(a: Int): String = s"Int($a)"

  given Show[String] with
    def show(a: String): String = s"'$a'"

  /** An instance built from another: a Show[List[A]] exists whenever a Show[A] exists. */
  given [A](using inner: Show[A]): Show[List[A]] with
    def show(list: List[A]): String = list.map(inner.show).mkString("[", ", ", "]")

case class User(name: String, age: Int)

object User:
  /** An instance for our own type, in its own companion. A single-method trait can be a lambda. */
  given Show[User] = (user: User) => s"User ${user.name} (${user.age})"

/** `using`: the caller does not pass `show`; the compiler finds a given Show[A]. */
def printAll[A](items: List[A])(using show: Show[A]): Unit =
  items.foreach(item => println(s"  ${show.show(item)}"))

/** Context bound `[A: Show]` is short for `(using Show[A])`. `summon` fetches it. */
def describe[A: Show](a: A): String = s"described: ${summon[Show[A]].show(a)}"

@main def run(): Unit =
  section("getting an instance")
  println(Show[Int].show(5))

  section("using / context bounds")
  println(describe("text"))
  println(describe(List(1, 2, 3)))       // Show[List[Int]] built from Show[Int]
  println(describe(User("Ani", 20)))
  printAll(List(User("Budi", 22), User("Cici", 19)))
  // describe(3.14) // ✗ compile error: no given instance of type Show[Double]

  section("extension from the type class")
  import Show.given // bring the instances (and their `pretty` extension) into scope
  println(42.pretty)
