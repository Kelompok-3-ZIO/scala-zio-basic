// ZIO Test basics: assertions, failures, defects and test aspects.
// Run: scala-cli test .                  (every spec)
//      scala-cli test . -- -t "assert"   (only tests whose name contains "assert")
package ziotest

import effects.errors.{AppError, findUser}
import zio.*
import zio.test.*
import zio.test.TestAspect.*

object AssertionsSpec extends ZIOSpecDefault:

  def spec = suite("assertions")(

    suite("assertTrue and Assertion")(
      test("assertTrue takes plain Scala expressions") {
        assertTrue(1 + 1 == 2, "scala".startsWith("sc"), List(1, 2).contains(2))
      },
      test("assert with Assertion combinators") {
        assert(List(1, 2, 3))(Assertion.hasSize(Assertion.equalTo(3)) && Assertion.contains(2))
      },
      test("an effectful test is a for-comprehension") {
        for
          n <- ZIO.succeed(21)
          s <- ZIO.succeed("zio")
        yield assertTrue(n * 2 == 42, s.length == 3)
      }
    ),

    suite("failures and defects")(
      test("an expected failure, checked through .exit") {
        for exit <- ZIO.fail("boom").exit
        yield assertTrue(exit == Exit.fail("boom"))
      },
      test("Assertion.fails") {
        assertZIO(ZIO.fail("boom").exit)(Assertion.fails(Assertion.equalTo("boom")))
      },
      test("a defect, with Assertion.dies") {
        assertZIO(ZIO.die(RuntimeException("bug")).exit)(Assertion.dies(Assertion.hasMessage(Assertion.equalTo("bug"))))
      },
      test("flip turns the error into the success value") {
        for error <- findUser(99).flip
        yield assertTrue(error == AppError.NotFound(99))
      }
    ),

    suite("test aspects (@@)")(
      test("an ignored test is reported but not run")(assertTrue(false)) @@ ignore,
      test("must finish within a time limit")(ZIO.succeed(assertTrue(true))) @@ timeout(5.seconds)
    )
  ) @@ timed // report how long each test took
