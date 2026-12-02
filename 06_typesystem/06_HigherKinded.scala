// Higher-kinded types (F[_]) and type lambdas ([X] =>> ...).
// Run: scala-cli run . -M typesystem.higherkinded.run
package typesystem.higherkinded

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

final case class Box[A](value: A)

/** `F[_]` is a type CONSTRUCTOR (List, Option, Box...), not a complete type.
  * Functor = "something you can map over".
  */
trait Functor[F[_]]:
  def map[A, B](fa: F[A])(f: A => B): F[B]

given Functor[List] with
  def map[A, B](fa: List[A])(f: A => B): List[B] = fa.map(f)

given Functor[Box] with
  def map[A, B](fa: Box[A])(f: A => B): Box[B] = Box(f(fa.value))

/** Type lambda: Either has TWO type holes; fixing the left one gives a one-hole type. */
given Functor[[X] =>> Either[String, X]] with
  def map[A, B](fa: Either[String, A])(f: A => B): Either[String, B] = fa.map(f)

/** Works for ANY F that has a Functor. */
def double[F[_]](fa: F[Int])(using functor: Functor[F]): F[Int] = functor.map(fa)(_ * 2)

@main def run(): Unit =
  section("one function, many containers")
  println(double(List(1, 2, 3))) // List(2, 4, 6)
  println(double(Box(5)))        // Box(10)

  section("type lambda")
  val either: Either[String, Int] = Right(4)
  println(double[[X] =>> Either[String, X]](either)) // Right(8)
