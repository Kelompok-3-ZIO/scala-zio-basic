// The entity. Rules that only need the Todo itself live here, as methods.
package todo.domain

final case class Todo(id: TodoId, title: Title, status: TodoStatus):

  /** Rule: a todo can be completed only once. Returns a NEW Todo (immutable). */
  def complete: Either[TodoError, Todo] =
    if status == TodoStatus.Done then Left(TodoError.AlreadyDone(id))
    else Right(copy(status = TodoStatus.Done))
