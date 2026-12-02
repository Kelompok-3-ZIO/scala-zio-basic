// Service layer: the real service, with either the in-memory repository or a stub.
package todo.service

import todo.domain.*
import todo.repository.{InMemoryTodoRepository, TodoRepository}
import zio.*
import zio.test.*

/** A STUB repository: always returns one completed todo and ignores saves.
  * The service accepts any TodoRepository, so it can be tested with this one.
  */
final class AlwaysDoneRepository extends TodoRepository:
  private val done = Todo(TodoId(7), Title.from("already finished").toOption.get, TodoStatus.Done)
  def nextId: UIO[TodoId]                 = ZIO.succeed(TodoId(7))
  def find(id: TodoId): UIO[Option[Todo]] = ZIO.some(done)
  def save(todo: Todo): UIO[Unit]         = ZIO.unit
  def all: UIO[List[Todo]]                = ZIO.succeed(List(done))

object ServiceSpec extends ZIOSpecDefault:

  def spec = suite("service layer")(

    suite("with the in-memory repository")(
      test("create assigns increasing ids") {
        for
          a <- ZIO.serviceWithZIO[TodoService](_.create("first"))
          b <- ZIO.serviceWithZIO[TodoService](_.create("second"))
        yield assertTrue(a.id.value == 1, b.id.value == 2)
      },
      test("an unknown id fails with NotFound") {
        for error <- ZIO.serviceWithZIO[TodoService](_.complete(TodoId(42))).flip
        yield assertTrue(error == TodoError.NotFound(TodoId(42)))
      }
    ).provide(TodoServiceLive.layer, InMemoryTodoRepository.layer), // a fresh repository for EACH test

    suite("with a stub repository")(
      test("completing an already-done todo fails with AlreadyDone") {
        for error <- ZIO.serviceWithZIO[TodoService](_.complete(TodoId(7))).flip
        yield assertTrue(error == TodoError.AlreadyDone(TodoId(7)))
      }
    ).provide(TodoServiceLive.layer, ZLayer.succeed[TodoRepository](AlwaysDoneRepository()))
  )
