// Service #1: a repository with in-memory state.
//
// The service pattern, used by every service in this folder:
//   1. trait   = WHAT the service can do
//   2. class   = HOW one implementation does it (dependencies come in through the constructor)
//   3. ZLayer  = the recipe to build it, in the companion object
package layers

import zio.*

trait UserRepo:
  def find(id: Int): UIO[Option[String]]
  def save(id: Int, name: String): UIO[Unit]

/** Ref = a safe mutable reference, ZIO's way to hold state. */
final case class InMemoryUserRepo(store: Ref[Map[Int, String]]) extends UserRepo:
  def find(id: Int): UIO[Option[String]]     = store.get.map(_.get(id))
  def save(id: Int, name: String): UIO[Unit] = store.update(_ + (id -> name))

object InMemoryUserRepo:
  /** ZLayer.fromZIO: building the service is itself an effect (creating the Ref). */
  val layer: ULayer[UserRepo] =
    ZLayer.fromZIO(Ref.make(Map(1 -> "ani")).map(InMemoryUserRepo(_)))
