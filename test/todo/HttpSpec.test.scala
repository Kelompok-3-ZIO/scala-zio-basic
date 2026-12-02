// HTTP layer: requests go through the routes in-process. No server, no network port.
package todo.http

import todo.repository.InMemoryTodoRepository
import todo.service.{TodoService, TodoServiceLive}
import zio.*
import zio.http.*
import zio.schema.codec.JsonCodec.schemaBasedBinaryCodec
import zio.test.*

object HttpSpec extends ZIOSpecDefault:

  /** Sends one request through the routes. */
  def send(request: Request): URIO[TodoService, Response] =
    ZIO.scoped(TodoRoutes.routes.runZIO(request))

  def post(path: String, body: String): Request =
    Request.post(URL.decode(path).toOption.get, Body.fromString(body))

  def get(path: String): Request =
    Request.get(URL.decode(path).toOption.get)

  def spec = suite("http layer")(
    test("POST /todos, then GET it back") {
      for
        created <- send(post("/todos", """{"title":"write tests"}"""))
        dto     <- created.body.to[TodoDto].orDie
        fetched <- send(get(s"/todos/${dto.id}"))
      yield assertTrue(created.status == Status.Created, dto.title == "write tests", fetched.status == Status.Ok)
    },
    test("domain errors become status codes") {
      for
        blank   <- send(post("/todos", """{"title":""}"""))
        badJson <- send(post("/todos", "not json"))
        missing <- send(get("/todos/999"))
        _       <- send(post("/todos", """{"title":"x"}"""))
        _       <- send(post("/todos/1/complete", ""))
        twice   <- send(post("/todos/1/complete", ""))
      yield assertTrue(
        blank.status == Status.BadRequest,
        badJson.status == Status.BadRequest,
        missing.status == Status.NotFound,
        twice.status == Status.Conflict
      )
    }
  ).provide(TodoServiceLive.layer, InMemoryTodoRepository.layer)
