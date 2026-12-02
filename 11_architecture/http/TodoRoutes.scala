// The endpoints. They only TRANSLATE:
//   HTTP request -> plain values -> TodoService -> DTO / status code -> HTTP response
// No business rule is written here.
package todo.http

import todo.domain.TodoId
import todo.service.TodoService
import zio.*
import zio.http.*
import zio.schema.codec.JsonCodec.schemaBasedBinaryCodec // enables body.to[A]

object TodoRoutes:

  /** Routes[Env, Err]: these routes need a TodoService; every error is already a Response. */
  val routes: Routes[TodoService, Response] = Routes(

    // plain text, no service needed
    Method.GET / Root -> handler(Response.text("Todo API. Try GET /todos")),

    // a list, with an optional query parameter: /todos?done=true
    Method.GET / "todos" -> handler { (request: Request) =>
      val doneFilter = request.queryParam("done").flatMap(_.toBooleanOption)
      ZIO.serviceWithZIO[TodoService](_.list).map: todos =>
        val dtos = todos.map(TodoDto.from).filter(dto => doneFilter.forall(_ == dto.done))
        Responses.json(dtos)
    },

    // a path parameter: int("id") parses the segment and passes it to the handler
    Method.GET / "todos" / int("id") -> handler { (id: Int, _: Request) =>
      ZIO.serviceWithZIO[TodoService](_.find(TodoId(id)))
        .mapBoth(Responses.fromTodoError, todo => Responses.json(TodoDto.from(todo)))
    },

    // a JSON body -> service -> 201 Created
    Method.POST / "todos" -> handler { (request: Request) =>
      for
        body <- request.body.to[CreateTodoDto].orElseFail(Responses.badBody)
        todo <- ZIO.serviceWithZIO[TodoService](_.create(body.title)).mapError(Responses.fromTodoError)
      yield Responses.json(TodoDto.from(todo), Status.Created)
    },

    Method.POST / "todos" / int("id") / "complete" -> handler { (id: Int, _: Request) =>
      ZIO.serviceWithZIO[TodoService](_.complete(TodoId(id)))
        .mapBoth(Responses.fromTodoError, todo => Responses.json(TodoDto.from(todo)))
    }
  )
