// Using Java classes from Scala, converting collections, auto-closing resources.
// Run: scala-cli run . -M extras.javainterop.run
package extras.javainterop

import scala.jdk.CollectionConverters.* // adds .asScala and .asJava
import scala.util.Using

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("Java collections")
  val javaList = java.util.ArrayList[String]()
  javaList.add("x")
  javaList.add("y")
  println(javaList.asScala.toList.map(_.toUpperCase)) // Java -> Scala
  println(List(1, 2).asJava.getClass.getSimpleName)    // Scala -> Java

  section("Java methods that may return null")
  println(Option(System.getenv("NOT_SET_VAR")).getOrElse("env var missing"))

  section("Using: closes the resource, even on failure")
  val lines = Using(scala.io.Source.fromString("line1\nline2"))(_.getLines().toList)
  println(lines) // Success(List(line1, line2))
