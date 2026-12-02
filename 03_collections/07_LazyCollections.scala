// LazyList, Iterator and view: elements are computed only when needed.
// Run: scala-cli run . -M collections.lazycollections.run
package collections.lazycollections

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** An infinite Fibonacci sequence. `lazy val` because it refers to itself. */
lazy val fibs: LazyList[BigInt] =
  BigInt(0) #:: BigInt(1) #:: fibs.zip(fibs.tail).map(_ + _)

@main def run(): Unit =
  section("LazyList can be infinite")
  val naturals = LazyList.from(1)
  println(naturals.filter(_ % 7 == 0).take(3).toList) // List(7, 14, 21)
  println(fibs.take(10).toList)

  section("Iterator: one pass only")
  println(Iterator.iterate(1)(_ * 2).take(8).toList) // powers of two

  section("view: no big intermediate collections")
  val firstThree = (1 to 1_000_000).view.map(_ * 2).filter(_ % 3 == 0).take(3).toList
  println(firstThree) // List(6, 12, 18)
