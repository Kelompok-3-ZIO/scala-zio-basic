// The real implementation: coordinates domain rules and the repository.
package todo.service

import todo.domain.*
import todo.repository.TodoRepository
import zio.*

final class TodoServiceLive(repo: TodoRepository) extends TodoService:

  /** validate (domain) -> new id (repository) -> save (repository) */
  def create(rawTitle: String): IO[TodoError, Todo] =
    for
      title <- ZIO.fromEither(Title.from(rawTitle))
      id    <- repo.nextId
      todo   = Todo(id, title, TodoStatus.Open)
      _     <- repo.save(todo)
    yield todo

  /** Option from the repository -> NotFound error when missing. */
  def find(id: TodoId): IO[TodoError, Todo] =
    repo.find(id).someOrFail(TodoError.NotFound(id))

  /** load -> apply the entity's rule -> save */
  def complete(id: TodoId): IO[TodoError, Todo] =
    for
      todo <- find(id)
      done <- ZIO.fromEither(todo.complete)
      _    <- repo.save(done)
    yield done

  def list: UIO[List[Todo]] = repo.all

object TodoServiceLive:
  /** Needs a TodoRepository, provides a TodoService. */
  val layer: URLayer[TodoRepository, TodoService] = ZLayer.fromFunction(TodoServiceLive(_))
