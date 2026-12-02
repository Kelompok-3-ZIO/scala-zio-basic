// Test services: in tests, ZIO swaps Clock, Console, Random... for controllable versions.
package ziotest

import zio.*
import zio.test.*

object TestServicesSpec extends ZIOSpecDefault:

  def spec = suite("test services")(
    test("TestClock: the test decides what time it is") {
      for
        _   <- TestClock.setTime(java.time.Instant.parse("2026-12-02T08:00:00Z"))
        now <- Clock.instant
      yield assertTrue(now.toString == "2026-12-02T08:00:00Z")
    },
    test("TestConsole: feed input, read the output") {
      for
        _      <- TestConsole.feedLines("Ani")
        name   <- Console.readLine
        _      <- Console.printLine(s"Hello $name")
        output <- TestConsole.output
      yield assertTrue(output.mkString.contains("Hello Ani"))
    }
  )
