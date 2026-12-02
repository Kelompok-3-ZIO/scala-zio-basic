// Composing traits: stackable traits (linearization) and self types.
// Run: scala-cli run . -M oop.traitcomposition.run
package oop.traitcomposition

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

// ── stackable traits ─────────────────────────────────────────────────────────

trait Pipeline:
  def process(text: String): String = text

trait Trim extends Pipeline:
  override def process(text: String): String = super.process(text.trim)

trait Upper extends Pipeline:
  override def process(text: String): String = super.process(text.toUpperCase)

/** The RIGHTMOST trait runs first: Upper, then Trim, then Pipeline. */
class Cleaner extends Pipeline, Trim, Upper

// ── self type ────────────────────────────────────────────────────────────────

trait Logger:
  def log(message: String): String = s"[LOG] $message"

/** `this: Logger =>` means: whoever extends Auditor must ALSO extend Logger. */
trait Auditor:
  this: Logger =>
  def audit(event: String): String = log(s"audit: $event")

class Bank extends Auditor, Logger
// class BadBank extends Auditor // ✗ compile error: BadBank is not a Logger

@main def run(): Unit =
  section("stackable traits")
  println(Cleaner().process("   hello   ") + "|") // HELLO|

  section("self type")
  println(Bank().audit("transfer"))
