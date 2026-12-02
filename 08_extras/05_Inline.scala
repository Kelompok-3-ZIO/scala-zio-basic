// `inline`: copied into the call site at compile time. `inline if` removes the unused branch.
// Run: scala-cli run . -M extras.inlining.run
package extras.inlining

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

inline val Debug = false

inline def debug(inline message: String): Unit =
  inline if Debug then println(s"[debug] $message") else ()

@main def run(): Unit =
  section("inline")
  debug("compiled away, because Debug = false")
  println("debug(...) produced no output")
