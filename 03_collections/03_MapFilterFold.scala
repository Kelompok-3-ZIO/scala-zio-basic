// The core transformations: map, filter, flatMap, collect, fold, reduce, scan.
// Run: scala-cli run . -M collections.mapfilterfold.run
package collections.mapfilterfold

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  val nums = List(5, 3, 8, 1, 9, 2)

  section("map: transform every element")
  println(nums.map(_ * 10)) // List(50, 30, 80, 10, 90, 20)

  section("filter: keep some elements")
  println(nums.filter(_ % 2 == 0))    // List(8, 2)
  println(nums.filterNot(_ % 2 == 0)) // List(5, 3, 1, 9)

  section("flatMap / flatten")
  println(List(1, 2, 3).flatMap(n => List(n, n))) // List(1, 1, 2, 2, 3, 3)
  println(List(List(1, 2), List(3)).flatten)      // List(1, 2, 3)

  section("collect: filter and map in one step")
  println(nums.collect { case n if n > 4 => s"big:$n" }) // List(big:5, big:8, big:9)

  section("aggregates")
  println(nums.sum)     // 28
  println(nums.product) // 2160
  println(nums.max)     // 9

  section("fold / reduce / scan")
  println(nums.foldLeft(0)(_ + _))                // 28: start value, then combine left to right
  println(nums.foldLeft("")((text, n) => text + n)) // "538192": result type can differ
  println(nums.reduce(_ max _))                   // 9: like fold without a start (fails on empty)
  println(nums.scanLeft(0)(_ + _))                // List(0, 5, 8, 16, 17, 26, 28): running totals
