// Searching, sorting, slicing, grouping and zipping.
// Run: scala-cli run . -M collections.searchsortgroup.run
package collections.searchsortgroup

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  val nums  = List(5, 3, 8, 1, 9, 2)
  val words = List("apple", "banana", "avocado", "cherry", "blueberry")

  section("search / test")
  println(nums.find(_ > 6))   // Some(8): the first match
  println(nums.exists(_ > 6)) // true
  println(nums.forall(_ > 0)) // true
  println(nums.count(_ > 4))  // 3
  println(nums.contains(8))   // true

  section("sort")
  println(nums.sorted)                // List(1, 2, 3, 5, 8, 9)
  println(nums.sortWith(_ > _))       // descending
  println(words.sortBy(_.length))     // by a key
  println(words.maxBy(_.length))      // blueberry

  section("slice")
  println(nums.take(2))           // List(5, 3)
  println(nums.drop(4))           // List(9, 2)
  println(nums.takeWhile(_ != 8)) // List(5, 3)
  println(nums.reverse)
  println(List(1, 1, 2).distinct) // List(1, 2)

  section("group / partition")
  println(words.groupBy(_.head)) // Map(a -> List(apple, avocado), b -> ..., c -> ...)
  val (small, big) = nums.partition(_ < 5)
  println(s"small=$small big=$big")
  println(nums.grouped(2).toList) // chunks of 2

  section("zip")
  println(words.zip(nums))   // pairs; stops at the shorter list
  println(words.zipWithIndex.map((word, i) => s"$i:$word"))
  println(List(("a", 1), ("b", 2)).unzip) // (List(a, b),List(1, 2))

  section("mkString: join into text")
  println(words.mkString(", "))
  println(words.mkString("[", " | ", "]"))
