// The storage CONTRACT (a "port"). The service depends on this trait only,
// so the storage can be swapped (in-memory, SQLite, a test stub) without touching it.
package todo.repository

import todo.domain.{Todo, TodoId}
import zio.*

trait TodoRepository:
  /** A fresh, unused id. */
  def nextId: UIO[TodoId]
  def find(id: TodoId): UIO[Option[Todo]]
  /** Insert or replace, by id. */
  def save(todo: Todo): UIO[Unit]
  def all: UIO[List[Todo]]
