// Service #4: a scoped layer, acquired when the app starts and released when it stops.
package layers

import zio.*

trait Database:
  def query(sql: String): UIO[String]

final class FakeDatabase extends Database:
  def query(sql: String): UIO[String] = ZIO.succeed(s"result of '$sql'")

object Database:
  private val open: UIO[Database] = ZIO.succeed:
    println("  [db] connection opened")
    FakeDatabase()

  private def close(db: Database): UIO[Unit] =
    ZIO.succeed(println("  [db] connection closed"))

  val layer: ULayer[Database] = ZLayer.scoped(ZIO.acquireRelease(open)(close))
