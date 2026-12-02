// Abstract classes, inheritance, override, super, protected and final.
// Run: scala-cli run . -M oop.inheritance.run
package oop.inheritance

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

abstract class Animal(val name: String):
  def sound: String // abstract member
  def speak(): String = s"$name says $sound"
  protected def secret = "only subclasses can see me"

class Dog(name: String) extends Animal(name):
  def sound = "Woof"
  def reveal(): String = secret // allowed: Dog is a subclass

/** `final`: nobody can extend Puppy. `override` is required to replace a concrete member. */
final class Puppy(name: String) extends Dog(name):
  override def sound = "Yip"
  override def speak(): String = super.speak() + "!" // call the parent version

@main def run(): Unit =
  section("dynamic dispatch")
  val animals: List[Animal] = List(Dog("Rex"), Puppy("Bit"))
  animals.foreach(animal => println(animal.speak())) // each uses its own sound

  section("protected")
  println(Dog("Rex").reveal())
  // Dog("Rex").secret // ✗ protected: not visible from outside
