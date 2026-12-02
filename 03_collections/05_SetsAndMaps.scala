// Set (unique values) and Map (key -> value).
// Run: scala-cli run . -M collections.setsandmaps.run
package collections.setsandmaps

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  section("Set")
  val a = Set(1, 2, 3)
  val b = Set(2, 3, 4)
  println(a + 9)             // add
  println(a - 1)             // remove
  println(a.union(b))        // Set(1, 2, 3, 4)
  println(a.intersect(b))    // Set(2, 3)
  println(a.diff(b))         // Set(1)
  println(a(2))              // true: "does it contain 2?"

  section("Map: reading")
  val ages = Map("ani" -> 20, "budi" -> 22)
  println(ages("ani"))              // 20 (throws if the key is missing!)
  println(ages.get("zed"))          // None: safe lookup
  println(ages.getOrElse("zed", 0)) // 0
  println(ages.keys.toList)
  println(ages.values.sum)

  section("Map: 'changing' (returns a new Map)")
  println(ages + ("cici" -> 19))  // add or replace
  println(ages.updated("ani", 21))
  println(ages - "budi")          // remove a key

  section("Map: transforming")
  println(ages.map((name, age) => name.toUpperCase -> (age + 1)))
  println(ages.filter((_, age) => age > 21))
  println(ages.view.mapValues(_ * 2).toMap)

  section("Map: looping")
  for (name, age) <- ages do println(s"  $name is $age")
