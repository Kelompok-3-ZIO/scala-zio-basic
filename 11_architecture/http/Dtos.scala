// DTOs: the JSON shapes of the API. Kept apart from the domain on purpose:
// the API uses plain Int / String / Boolean, so renaming something inside the domain
// never breaks API clients.
package todo.http

import todo.domain.{Todo, TodoStatus}
import zio.schema.{DeriveSchema, Schema}

/** Response body for one todo: `{"id":1,"title":"learn scala","done":false}`. */
final case class TodoDto(id: Int, title: String, done: Boolean)

object TodoDto:
  given Schema[TodoDto] = DeriveSchema.gen[TodoDto]

  /** Domain -> DTO. The only place that knows both shapes. */
  def from(todo: Todo): TodoDto =
    TodoDto(todo.id.value, todo.title.text, todo.status == TodoStatus.Done)

/** Request body for POST /todos: `{"title":"..."}`. */
final case class CreateTodoDto(title: String)

object CreateTodoDto:
  given Schema[CreateTodoDto] = DeriveSchema.gen[CreateTodoDto]

/** Error body: `{"detail":"..."}`. */
final case class ErrorDto(detail: String)

object ErrorDto:
  given Schema[ErrorDto] = DeriveSchema.gen[ErrorDto]
