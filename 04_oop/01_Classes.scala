// Classes: constructor parameters, fields, methods, auxiliary constructors, setters.
// Run: scala-cli run . -M oop.classes.run
package oop.classes

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Constructor parameters:
  *   `val`        = public, read-only field
  *   `private var` = mutable field, visible only inside the class
  *   no keyword   = just a parameter, not visible from outside
  */
class Account(val owner: String, private var balance: Double, currency: String):
  require(balance >= 0, "balance must be >= 0") // runs when the object is created

  /** Auxiliary constructor: must call another constructor first. */
  def this(owner: String) = this(owner, 0.0, "IDR")

  /** Changes state and returns `this`, so calls can be chained. */
  def deposit(amount: Double): Account =
    balance += amount
    this

  /** A getter-style method: no parentheses. */
  def current: Double = balance

  override def toString: String = s"Account($owner, $balance $currency)"
end Account // optional end marker (Scala 3), handy for long classes

/** `def x_=(value)` lets callers write `obj.x = value`, with validation. */
class Thermostat:
  private var _target = 20

  def target: Int = _target

  def target_=(value: Int): Unit =
    _target = value.max(10).min(30) // keep it between 10 and 30

@main def run(): Unit =
  section("creating objects (Scala 3: no `new` needed)")
  val account = Account("Ani", 100, "IDR")
  val empty   = Account("Budi") // uses the auxiliary constructor
  println(account)
  println(empty)

  section("fields and methods")
  account.deposit(50).deposit(25)
  println(account.owner)   // Ani
  println(account.current) // 175.0
  // account.balance       // ✗ private
  // account.currency      // ✗ not a field

  section("setter syntax")
  val thermostat = Thermostat()
  thermostat.target = 99 // calls target_=
  println(thermostat.target) // 30
