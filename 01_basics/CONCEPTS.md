# 01 basics: concepts

This folder covers the building blocks: declaring values, the basic types, strings, control flow, tuples and `Option`. The big idea to take away is that **almost everything in Scala is an expression that returns a value**: `if`, `match` and blocks included.

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Variables.scala` | `basics.variables.run` | `val`, `var`, `lazy val`, type inference |
| `02_Types.scala` | `basics.types.run` | basic types, conversions, `BigInt` / `BigDecimal`, the type hierarchy, `==` vs `eq` |
| `03_Strings.scala` | `basics.strings.run` | `s` / `f` / `raw` interpolators, `"""` multi-line strings, string methods |
| `04_ControlFlow.scala` | `basics.controlflow.run` | `if … then … else`, `match`, block values, `for … do`, `for … yield`, `while` |
| `05_Tuples.scala` | `basics.tuples.run` | tuples, destructuring, `->` |
| `06_Options.scala` | `basics.options.run` | `Option`, `Some` / `None`, `getOrElse`, `fold` |

---

## The shape of every file

```scala
package basics.variables          // the file's own namespace

def section(title: String): Unit = // a TOP-LEVEL function: no class or object needed
  println(...)

@main def run(): Unit =            // the entry point
  ...
```

- `package a.b` puts everything in the file into the namespace `a.b`.
- Scala 3 lets `def`, `val` and `type` live directly in a file ("top-level definitions"), with no wrapping `object`.
- `@main` turns a method into a program you can run. Its full name is `<package>.<method>`, so this one is `basics.variables.run`.
- `: Unit` is the return type. `Unit` means "returns nothing useful" (like `void`).
- The body is **indented** instead of wrapped in `{ }`. Indentation is the Scala 3 style.

---

## 1. Values: `val`, `var`, `lazy val` (01_Variables)

| Keyword | Can be reassigned? | When the right side runs |
|---|---|---|
| `val` | no | immediately |
| `var` | yes | immediately |
| `lazy val` | no | the first time it is read, then the result is cached |

```scala
val name: String = "Scala" // type written explicitly
val year = 2004            // type inferred as Int
var counter = 0
counter += 1
lazy val answer = expensiveComputation()
```

- **Type inference**: you can usually leave the type out; the compiler works it out. Writing it is still good for public definitions, because it documents intent.
- **Prefer `val`.** Functional code avoids reassignment: instead of changing a value, you make a new one. You will see `var` only for small local loops.
- A block can be the right side of a definition. Its **last line is the value** (more on this in section 4).

---

## 2. Types (02_Types)

| Type | Example literal | Notes |
|---|---|---|
| `Int` | `42` | 32-bit |
| `Long` | `42L` | 64-bit, `L` suffix |
| `Double` | `3.14` | default for decimals |
| `Float` | `3.14f` | `f` suffix |
| `Boolean` | `true` | |
| `Char` | `'A'` | single quotes |
| `String` | `"text"` | double quotes |
| `Unit` | `()` | the only value of type Unit |
| `BigInt` / `BigDecimal` | `BigInt(2)` / `BigDecimal("0.1")` | arbitrary size / exact decimals |

**Conversions** are methods: `i.toDouble`, `d.toInt` (cuts off the decimals), `"123".toInt`. `"abc".toInt` **throws an exception**, so prefer `"abc".toIntOption`, which returns `None` instead (see `Option` below).

**The type hierarchy:**

```
                 Any
          ┌───────┴────────┐
       AnyVal            AnyRef  (= java.lang.Object)
  Int, Double, Boolean   String, List, your classes...
       ...                  │
          └───────┬────────┘
               Nothing   (subtype of everything, has no values)
```

`val anything: Any = if b then 1 else "one"` compiles because both branches are `Any`.

**Equality:**
- `a == b` compares **values** (it calls `equals`, and is safe with `null`).
- `a eq b` compares **references**: is it the very same object?
- `String("hi")` creates an object without `new`. Scala 3 allows calling any class constructor like a function ("universal apply").

---

## 3. Strings (03_Strings)

| Syntax | Meaning | Example output |
|---|---|---|
| `s"Hello $name"` | insert a value | `Hello Ani` |
| `s"Next ${2026 + 1}"` | insert an expression with `${ }` | `Next 2027` |
| `f"$score%8.2f"` | printf-style formatting (`%-6s` left-pad, `%.2f` 2 decimals) | `   87.46` |
| `raw"\n"` | backslashes are not processed | `\n` |
| `"""..."""` | multi-line string | |
| `.stripMargin` | remove the indentation up to each `\|` | |

A `String` is also a **collection of `Char`**, so collection methods work on it: `filter`, `count`, `map`, `distinct`, `toList`. Folder 03 covers those methods in depth.

> In Scala 3, `someList + " "` does **not** compile. Join values into text with `s"..."` or `mkString`.

---

## 4. Expressions and control flow (04_ControlFlow)

### `if` returns a value

```scala
def parity(n: Int): String =
  if n % 2 == 0 then "even" else "odd"
```

There is no `cond ? a : b`; `if` already is that. Scala 3 uses `then` and needs no parentheses around the condition.

### `match` returns a value

```scala
def size(n: Int): String = n match
  case 0           => "zero"
  case 1 | 2 | 3   => "small"   // | = any of these
  case x if x < 10 => "medium"  // a guard: an extra condition, x is bound to n
  case _           => "large"   // _ = anything (the default case)
```

Cases are tried top to bottom, and the first match wins. If nothing matches, it throws a `MatchError`, so usually end with `case _`. Folder 05 shows every kind of pattern.

### A block's value is its last expression

```scala
val total =
  val a = 10
  val b = 20
  a + b      // total = 30
```

This is why methods never need `return`.

### Loops

| Syntax | Meaning |
|---|---|
| `for i <- 1 to 3 do ...` | 1, 2, 3 (`to` includes the end) |
| `for i <- 0 until 3 do ...` | 0, 1, 2 (`until` excludes the end) |
| `for i <- 10 to 0 by -5 do ...` | 10, 5, 0 (`by` sets the step) |
| `for i <- xs; j <- ys; if i != j do ...` | nested loops with a filter (written on separate lines in the file) |
| `for i <- 1 to 5 yield i * i` | **builds a new collection** instead of looping for side effects |
| `while cond do ...` | a plain loop (rare in functional code) |

`for … do` is for side effects such as printing; it returns `Unit`. `for … yield` produces a value. The `yield` form becomes very important later: the same syntax chains `Option`, `Either` and ZIO effects.

---

## 5. Tuples (05_Tuples)

A tuple groups a **fixed number** of values, each with its own type.

```scala
val pair: (String, Int) = ("Ani", 20)
pair._1                 // "Ani"
triple(2)               // index access (Scala 3), from 0
val (who, age) = pair   // destructuring into two vals
val (first, _, flag) = triple // _ skips a position
"key" -> "value"        // the same as ("key", "value"); used to build Maps
(1, "a") ++ (2.0, 'c')  // Scala 3: tuples can be concatenated
```

Use tuples for short-lived groupings, such as returning two values. When the values have a meaning, use a `case class` (folder 04) so the fields have names.

---

## 6. `Option` (06_Options)

`Option[A]` means "maybe an A". It has exactly two shapes:

- `Some(value)`: there is a value
- `None`: there is no value

It replaces `null`. The type tells the caller "this might be missing", and the compiler makes them deal with it.

| Method | `Some(5)` gives | `None` gives |
|---|---|---|
| `.map(_ * 2)` | `Some(10)` | `None` |
| `.getOrElse(0)` | `5` | `0` |
| `.fold("empty")(n => s"got $n")` | `"got 5"` | `"empty"` |
| `.filter(_ > 10)` | `None` | `None` |
| `.orElse(Some(-1))` | `Some(5)` | `Some(-1)` |

```scala
findAge("budi") match
  case Some(age) => println(s"budi is $age")
  case None      => println("unknown")

Option(javaValueThatMayBeNull) // null becomes None
```

`Option` is the first example of **errors as values**, which this whole repo builds on: `Either` in folder 05, then typed ZIO errors in folder 09.

---

## Takeaways

1. Prefer `val`; let the compiler infer types where they are obvious.
2. `if`, `match` and blocks all produce values, so you rarely need `var` or `return`.
3. `for … yield` builds values. Remember its shape, because it comes back for `Option`, `Either` and ZIO.
4. Never use `null`; use `Option`.
