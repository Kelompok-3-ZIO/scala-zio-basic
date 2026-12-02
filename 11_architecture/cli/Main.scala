// Presentation #1: a console "UI" on top of TodoService.
// Run: scala-cli run . -M todo.cli.Main
package todo.cli

import todo.domain.{Todo, TodoError, TodoId}
import todo.repository.InMemoryTodoRepository
import todo.service.{TodoService, TodoServiceLive}
import zio.*

/** Runs one command and prints the result or the error. Never fails. */
def attempt(label: String)(command: IO[TodoError, Todo]): UIO[Unit] =
  command
    .fold(error => s"FAILED: ${message(error)}", todo => s"ok:     ${show(todo)}")
    .flatMap(line => Console.printLine(f"$label%-24s $line").orDie)

/** The program only knows the TodoService TRAIT, not how it is built. */
val program: URIO[TodoService, Unit] =
  for
    service <- ZIO.service[TodoService]
    _       <- attempt("create 'learn scala'")(service.create("learn scala"))
    _       <- attempt("create '  learn zio  '")(service.create("  learn zio  "))
    _       <- attempt("create ''")(service.create(""))
    _       <- attempt("complete #1")(service.complete(TodoId(1)))
    _       <- attempt("complete #1 again")(service.complete(TodoId(1)))
    _       <- attempt("complete #99")(service.complete(TodoId(99)))
    todos   <- service.list
    _       <- Console.printLine("\nall todos:").orDie
    _       <- ZIO.foreachDiscard(todos)(todo => Console.printLine(s"  ${show(todo)}").orDie)
  yield ()

object Main extends ZIOAppDefault:

  /** Wiring: the only place that names the concrete implementations. */
  def run = program.provide(TodoServiceLive.layer, InMemoryTodoRepository.layer)
