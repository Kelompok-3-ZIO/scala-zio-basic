// What the app can DO (the use cases). Presentation layers depend on this trait only.
// The return types say exactly what can fail: IO[TodoError, ...].
package todo.service

import todo.domain.{Todo, TodoError, TodoId}
import zio.*

trait TodoService:
  def create(rawTitle: String): IO[TodoError, Todo]
  def find(id: TodoId): IO[TodoError, Todo]
  def complete(id: TodoId): IO[TodoError, Todo]
  def list: UIO[List[Todo]]
