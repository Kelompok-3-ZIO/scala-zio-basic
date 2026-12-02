// sealed trait: the other way to build an ADT, when cases need their own methods.
// Prefer enum; use a sealed trait when cases need different members or extend other traits.
// Run: scala-cli run . -M patterns.sealedtraits.run
package patterns.sealedtraits

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** `sealed`: all subtypes are in this file, so the compiler can check matches are complete. */
sealed trait Vehicle:
  def wheels: Int

final case class Bike(owner: String) extends Vehicle:
  def wheels = 2

final case class Car(plate: String) extends Vehicle:
  def wheels = 4
  def honk: String = "beep" // only Car has this

def describe(vehicle: Vehicle): String = vehicle match
  case Bike(owner) => s"$owner's bike, ${vehicle.wheels} wheels"
  case car: Car    => s"car ${car.plate} says ${car.honk}" // type pattern gives a Car

@main def run(): Unit =
  section("matching on a sealed trait")
  println(describe(Bike("Ani")))
  println(describe(Car("B 1234 UI")))
