// Givens outside a companion object must be imported. You can also pass one explicitly.
// Run: scala-cli run . -M givens.importing.run
package givens.importing

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

case class User(name: String, age: Int)

object CustomOrderings:
  /** Sort users by age, then by name. */
  given byAge: Ordering[User] = Ordering.by(user => (user.age, user.name))

@main def run(): Unit =
  val users = List(User("Cici", 19), User("Ani", 20), User("Bob", 19))

  section("import X.given")
  import CustomOrderings.given // or: import CustomOrderings.byAge
  println(users.sorted)

  section("passing an instance explicitly with `using`")
  val byName: Ordering[User] = Ordering.by(_.name)
  println(users.sorted(using byName))
