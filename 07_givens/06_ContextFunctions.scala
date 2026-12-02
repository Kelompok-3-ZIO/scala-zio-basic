// Context functions (A ?=> B): a function whose argument arrives as a given.
// Run: scala-cli run . -M givens.contextfunctions.run
package givens.contextfunctions

/** Prints a section header so the output is easy to match with the code. */
def section(title: String): Unit =
  println(s"\n── $title ${"─" * (60 - title.length).max(0)}")

case class RequestId(value: String)

/** Needs a RequestId, but nobody passes it by hand: it comes from the given in scope. */
def logLine(message: String): RequestId ?=> String =
  s"[${summon[RequestId].value}] $message"

def handleRequest(): String =
  given RequestId = RequestId("req-42") // a local given
  logLine("handling request")           // RequestId supplied automatically

@main def run(): Unit =
  section("context functions")
  println(handleRequest())
  given RequestId = RequestId("main")
  println(logLine("from main"))
