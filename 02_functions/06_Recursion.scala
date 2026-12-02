// Recursion and tail recursion (@tailrec).
// Run: scala-cli run . -M functions.recursion.run
package functions.recursion

import scala.annotation.tailrec

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

/** Plain recursion. Each call waits for the next one, so a big n can overflow the stack. */
def factorial(n: Int): BigInt =
  if n <= 1 then 1 else n * factorial(n - 1)

/** Tail recursion: the recursive call is the LAST step, so the compiler turns it into a loop.
  * `@tailrec` makes it a compile error if the call is not in tail position.
  */
def factorialTail(n: Int): BigInt =
  @tailrec
  def loop(i: Int, accumulator: BigInt): BigInt =
    if i <= 1 then accumulator else loop(i - 1, accumulator * i)
  loop(n, 1)

/** Recursion combined with pattern matching. */
def fib(n: Int): Int = n match
  case 0 | 1 => n
  case _     => fib(n - 1) + fib(n - 2)

/** Recursion over a List: an empty list, or a head followed by a tail. */
def sum(list: List[Int]): Int = list match
  case Nil          => 0
  case head :: tail => head + sum(tail)

@main def run(): Unit =
  section("recursion")
  println(factorial(10))           // 3628800
  println(factorialTail(25))       // 15511210043330985984000000
  println((0 to 10).map(fib))      // Vector(0, 1, 1, 2, 3, 5, 8, ...)
  println(sum(List(1, 2, 3, 4)))   // 10
