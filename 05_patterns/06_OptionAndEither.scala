// Errors as values: Option (might be missing) and Either (failure with details).
// Run: scala-cli run . -M patterns.optioneither.run
package patterns.optioneither

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Option: there may be no user with this id. */
def findUser(id: Int): Option[String] = Map(1 -> "ani", 2 -> "budi").get(id)

/** Either: Left = error with a reason, Right = success. */
def parseAge(text: String): Either[String, Int] =
  text.toIntOption match
    case None             => Left(s"'$text' is not a number")
    case Some(n) if n < 0 => Left(s"age cannot be negative: $n")
    case Some(n)          => Right(n)

/** An error enum is better than a String: callers can match on each case. */
enum SignupError:
  case MissingName
  case BadAge(reason: String)

final case class Signup(name: String, age: Int)

/** Chain Eithers with a for-comprehension: it stops at the first Left. */
def signup(name: String, ageText: String): Either[SignupError, Signup] =
  for
    validName <- Either.cond(name.nonEmpty, name, SignupError.MissingName)
    age       <- parseAge(ageText).left.map(reason => SignupError.BadAge(reason))
  yield Signup(validName, age)

@main def run(): Unit =
  section("Option")
  println(findUser(1))                     // Some(ani)
  println(findUser(9).getOrElse("guest"))  // guest
  println(findUser(1).map(_.toUpperCase))  // Some(ANI)
  println(findUser(9).toRight("not found")) // Option -> Either: Left(not found)

  section("Either")
  println(parseAge("20"))            // Right(20)
  println(parseAge("x"))             // Left('x' is not a number)
  println(parseAge("20").map(_ + 1)) // map changes the Right side only
  println(parseAge("x").fold(error => s"error: $error", age => s"age $age"))

  section("chaining with an error enum")
  println(signup("Ani", "20"))  // Right(Signup(Ani,20))
  println(signup("", "20"))     // Left(MissingName)
  println(signup("Ani", "abc")) // Left(BadAge(...))

  section("handling every error case")
  signup("Ani", "-3") match
    case Right(result)                    => println(s"  ok $result")
    case Left(SignupError.MissingName)    => println("  name missing")
    case Left(SignupError.BadAge(reason)) => println(s"  bad age: $reason")
