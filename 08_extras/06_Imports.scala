// Import forms: several names, renaming, wildcard. Plus number literal tricks.
// Run: scala-cli run . -M extras.imports.run
package extras.imports

import java.time.{LocalDate, Duration as JavaDuration} // several names, one renamed
import scala.collection.mutable as mutableCollections  // rename a package
import scala.math.*                                    // wildcard: everything

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("imports")
  println(LocalDate.of(2026, 12, 2).plusDays(30))
  println(JavaDuration.ofMinutes(90))       // PT1H30M
  println(mutableCollections.ArrayBuffer(1, 2))
  println(max(3, 7))                        // from scala.math.*
  println(pow(2, 10))

  section("number literals")
  println(1_000_000)          // underscores for readability
  println(0xFF)               // hexadecimal: 255
  println("%05d".format(42))  // 00042
