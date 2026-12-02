// One implementation of the contract (an "adapter"): everything kept in memory.
package todo.repository

import todo.domain.{Todo, TodoId}
import zio.*

/** Ref is ZIO's safe mutable variable. */
final class InMemoryTodoRepository(store: Ref[Map[TodoId, Todo]], lastId: Ref[Int]) extends TodoRepository:
  def nextId: UIO[TodoId]                 = lastId.updateAndGet(_ + 1).map(TodoId(_))
  def find(id: TodoId): UIO[Option[Todo]] = store.get.map(_.get(id))
  def save(todo: Todo): UIO[Unit]         = store.update(_.updated(todo.id, todo))
  def all: UIO[List[Todo]]                = store.get.map(_.values.toList.sortBy(_.id.value))

object InMemoryTodoRepository:
  /** Starts empty. Building it is an effect because the Refs must be created. */
  val layer: ULayer[TodoRepository] = ZLayer.fromZIO:
    for
      store  <- Ref.make(Map.empty[TodoId, Todo])
      lastId <- Ref.make(0)
    yield InMemoryTodoRepository(store, lastId)
