// Traits: interfaces that can also contain implemented methods.
// Run: scala-cli run . -M oop.traits.run
package oop.traits

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

trait Greeter:
  def name: String                          // abstract: subclasses must define it
  def greet(): String = s"Hello from $name" // concrete: inherited as-is

trait Logger:
  def log(message: String): String = s"[LOG] $message"

/** Scala 3: traits can take parameters. */
trait Tagged(val tag: String)

/** A class can mix in several traits: `extends A, B, C`. */
class Service(val name: String) extends Greeter, Logger, Tagged("svc"):
  def start(): String = log(greet())

@main def run(): Unit =
  section("mixing in traits")
  val service = Service("billing")
  println(service.start()) // [LOG] Hello from billing
  println(service.tag)     // svc
  println(service.isInstanceOf[Logger]) // true

  section("anonymous implementation")
  val anonymous = new Greeter:
    def name = "an anonymous class"
  println(anonymous.greet())
