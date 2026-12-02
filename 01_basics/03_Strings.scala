// Strings: interpolation, multi-line text, everyday methods.
// Run: scala-cli run . -M basics.strings.run
package basics.strings

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

@main def run(): Unit =
  val name  = "Ani"
  val score = 87.456

  section("interpolators")
  println(s"Hello $name")                  // s: insert a value
  println(s"Next year is ${2026 + 1}")     // ${...}: insert an expression
  println(f"$name%-6s|$score%8.2f|")       // f: printf-style formatting
  println(raw"no escape: \n stays as text") // raw: backslashes are not processed

  section("multi-line strings")
  val sql =
    """|SELECT *
       |FROM users
       |WHERE id = 1""".stripMargin // stripMargin removes everything up to |
  println(sql)

  section("common methods")
  val text = "  Functional Programming  "
  println(text.trim)                  // "Functional Programming"
  println(text.trim.toUpperCase)
  println(text.contains("Func"))      // true
  println(text.trim.split(" ").toList) // List(Functional, Programming)
  println("abc".reverse)              // cba
  println("ha" * 3)                   // hahaha
  println("scala".capitalize)         // Scala
  println("scala".charAt(0))          // s
  println("scala".substring(1, 3))    // ca
  println("a,b,,c".split(",").filter(_.nonEmpty).mkString("[", ";", "]")) // [a;b;c]

  section("a String is a collection of Char")
  val hello = "hello world"
  println(hello.filter(_ != 'o'))   // hell wrld
  println(hello.count(_ == 'l'))    // 3
  println(hello.map(_.toUpper))     // HELLO WORLD
  println(hello.distinct)           // helo wrd
  println(hello.toList.take(3))     // List(h, e, l)
