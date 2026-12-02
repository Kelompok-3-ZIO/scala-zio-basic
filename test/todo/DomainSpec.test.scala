// Domain layer: pure functions, so nothing to provide and no ZIO needed.
package todo.domain

import zio.test.*

object DomainSpec extends ZIOSpecDefault:

  def spec = suite("domain layer")(
    test("blank or too-long titles are rejected") {
      assertTrue(
        Title.from("   ").isLeft,
        Title.from("x" * 51).isLeft,
        Title.from("  ok  ").map(_.text) == Right("ok")
      )
    },
    test("a todo can be completed only once") {
      val todo = Todo(TodoId(1), Title.from("t").toOption.get, TodoStatus.Open)
      val once = todo.complete
      assertTrue(once.map(_.status) == Right(TodoStatus.Done), once.flatMap(_.complete).isLeft)
    }
  )
