// Value object for ids. Opaque: outside this file a TodoId is NOT an Int,
// so a user id or a page number can't be passed by mistake.
package todo.domain

opaque type TodoId = Int

object TodoId:
  def apply(n: Int): TodoId = n

  extension (id: TodoId) def value: Int = id
