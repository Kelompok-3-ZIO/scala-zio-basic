// Everything that can expectedly go wrong, in domain words. No HTTP status codes here.
package todo.domain

enum TodoError:
  case InvalidTitle(reason: String)
  case NotFound(id: TodoId)
  case AlreadyDone(id: TodoId)
