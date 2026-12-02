// Resources: acquireRelease, scoped and ensuring. The release ALWAYS runs.
// Run: scala-cli run . -M effects.resources.Main
package effects.resources

import zio.*

/** Prints a section header (as an effect, so it fits in a for-comprehension). */
def section(title: String): UIO[Unit] =
  ZIO.succeed(println(s"\n── $title ${"─" * (60 - title.length).max(0)}"))

/** Opens a "file"; the close step is registered at the same time. */
def openFile(name: String): ZIO[Scope, Nothing, String] =
  val open = ZIO.succeed:
    println(s"  open $name")
    name
  def close(file: String) = ZIO.succeed(println(s"  close $file"))
  ZIO.acquireRelease(open)(close)

/** ZIO.scoped closes everything opened inside it when the block ends, in reverse order. */
val useTwoFiles: UIO[Unit] = ZIO.scoped:
  for
    a <- openFile("a.txt")
    b <- openFile("b.txt")
    _ <- ZIO.succeed(println(s"  using $a and $b"))
  yield ()

object Main extends ZIOAppDefault:

  def run =
    for
      _ <- section("acquireRelease + scoped")
      _ <- useTwoFiles

      _ <- section("ensuring: a finalizer that runs even on failure")
      _ <- ZIO.fail("oops")
             .ensuring(ZIO.succeed(println("  ensuring ran despite the failure")))
             .ignore
    yield ()
