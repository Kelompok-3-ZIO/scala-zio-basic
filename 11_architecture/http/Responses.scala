// Building HTTP responses, and translating domain errors into status codes.
package todo.http

import todo.domain.TodoError
import zio.http.*
import zio.schema.Schema
import zio.schema.codec.JsonCodec.schemaBasedBinaryCodec // enables Body.from(value)

object Responses:

  /** Any value with a Schema -> a JSON response (200 unless told otherwise). */
  def json[A: Schema](value: A, status: Status = Status.Ok): Response =
    Response(status = status, body = Body.from(value))
      .addHeader(Header.ContentType(MediaType.application.json))

  /** Domain error -> HTTP status. Same idea as todo.cli.message, but for HTTP. */
  def fromTodoError(error: TodoError): Response = error match
    case TodoError.InvalidTitle(reason) => json(ErrorDto(reason), Status.BadRequest)
    case TodoError.NotFound(id)         => json(ErrorDto(s"todo ${id.value} not found"), Status.NotFound)
    case TodoError.AlreadyDone(id)      => json(ErrorDto(s"todo ${id.value} is already done"), Status.Conflict)

  val badBody: Response = json(ErrorDto("""expected {"title": "..."}"""), Status.BadRequest)
