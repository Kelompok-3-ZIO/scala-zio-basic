// Property-based testing: one test, run with many generated inputs.
package ziotest

import todo.domain.Title
import zio.test.*

object PropertySpec extends ZIOSpecDefault:

  def spec = suite("property-based testing")(
    test("reversing a list twice gives the original list") {
      check(Gen.listOf(Gen.alphaChar))(list => assertTrue(list.reverse.reverse == list))
    },
    test("any non-blank title of up to 50 characters is accepted") {
      check(Gen.alphaNumericStringBounded(1, 50))(raw => assertTrue(Title.from(raw).isRight))
    }
  )
