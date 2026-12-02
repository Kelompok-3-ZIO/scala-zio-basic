// Presentation #2: a REST API on top of the SAME TodoService as the console app.
// Run: scala-cli run . -M todo.http.Main      (http://localhost:8081, Ctrl+C to stop)
//
//   curl localhost:8081/
//   curl -X POST localhost:8081/todos -d '{"title":"learn scala"}'
//   curl -X POST localhost:8081/todos -d '{"title":""}'          -> 400
//   curl localhost:8081/todos
//   curl "localhost:8081/todos?done=false"
//   curl localhost:8081/todos/1
//   curl -X POST localhost:8081/todos/1/complete
//   curl -X POST localhost:8081/todos/1/complete                -> 409
package todo.http

import todo.repository.InMemoryTodoRepository
import todo.service.{TodoService, TodoServiceLive}
import zio.*
import zio.http.*

/** Middleware is attached with @@ and applies to every route. */
val app: Routes[TodoService, Response] =
  TodoRoutes.routes @@ Middleware.requestLogging() @@ Middleware.addHeader("X-Powered-By", "ZIO")

object Main extends ZIOAppDefault:

  /** The same layers as todo.cli.Main: only the presentation changed. */
  def run =
    Console.printLine("Listening on http://localhost:8081") *>
      Server.serve(app).provide(
        Server.defaultWithPort(8081),
        TodoServiceLive.layer,
        InMemoryTodoRepository.layer
      )
