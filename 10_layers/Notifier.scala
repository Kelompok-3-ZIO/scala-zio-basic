// Service #2: one trait, two implementations, plus the config the real one needs.
package layers

import zio.*

final case class NotifierConfig(prefix: String)

object NotifierConfig:
  /** ZLayer.succeed: a layer from a ready-made value. */
  val layer: ULayer[NotifierConfig] = ZLayer.succeed(NotifierConfig("[notify]"))

trait Notifier:
  def send(message: String): UIO[Unit]

/** The real implementation: prints to the console. */
final case class ConsoleNotifier(config: NotifierConfig) extends Notifier:
  def send(message: String): UIO[Unit] = ZIO.succeed(println(s"  ${config.prefix} $message"))

object ConsoleNotifier:
  /** ZLayer.fromFunction: the constructor parameters become the layer's input (NotifierConfig). */
  val layer: URLayer[NotifierConfig, Notifier] = ZLayer.fromFunction(ConsoleNotifier(_))

/** A test double: remembers messages instead of printing them. */
final case class RecordingNotifier(sent: Ref[List[String]]) extends Notifier:
  def send(message: String): UIO[Unit] = sent.update(message :: _)
