// How results and errors LOOK on the console.
package todo.cli

import todo.domain.{Todo, TodoError, TodoStatus}

/** Domain error -> text for a human. Exhaustive: a new error case won't compile until handled here. */
def message(error: TodoError): String = error match
  case TodoError.InvalidTitle(reason) => s"invalid title: $reason"
  case TodoError.NotFound(id)         => s"todo #${id.value} does not exist"
  case TodoError.AlreadyDone(id)      => s"todo #${id.value} is already done"

/** Todo -> one line like `[x] #1 learn scala`. */
def show(todo: Todo): String =
  val box = if todo.status == TodoStatus.Done then "[x]" else "[ ]"
  s"$box #${todo.id.value} ${todo.title.text}"
