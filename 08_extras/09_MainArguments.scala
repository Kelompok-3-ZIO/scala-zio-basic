// @main with typed parameters: the command-line arguments are parsed for you.
// Run: scala-cli run . -M extras.mainargs.run -- Ani 3
package extras.mainargs

@main def run(name: String, times: Int): Unit =
  for i <- 1 to times do println(s"$i. Hello, $name!")
