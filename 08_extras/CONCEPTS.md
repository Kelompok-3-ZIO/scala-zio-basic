# 08 extras: concepts

A collection of smaller Scala 3 features you will meet while reading real code. Each file is independent; read them in any order.

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_EndMarkers.scala` | `extras.endmarkers.run` | indentation syntax rules, `end` markers |
| `02_Operators.scala` | `extras.operators.run` | symbolic methods, `unary_-`, `infix`, `@targetName` |
| `03_ApplyUpdate.scala` | `extras.applyupdate.run` | `obj(i)` and `obj(i) = v` sugar |
| `04_Export.scala` | `extras.exports.run` | `export` clauses |
| `05_Inline.scala` | `extras.inlining.run` | `inline val`, `inline def`, `inline if`, inline parameters |
| `06_Imports.scala` | `extras.imports.run` | import forms: braces, `as`, `*`; number literals |
| `07_JavaInterop.scala` | `extras.javainterop.run` | `.asScala` / `.asJava`, nullable Java values, `Using` |
| `08_Assertions.scala` | `extras.assertions.run` | `assert`, `require`, `???`, seeded `Random` |
| `09_MainArguments.scala` | `extras.mainargs.run -- Ani 3` | `@main` with typed parameters |

---

## 1. Indentation and `end` markers (01_EndMarkers)

Scala 3 uses **significant indentation**: a block is everything indented further than the line that opened it.

| Construct | Keyword that introduces the block |
|---|---|
| `if cond then ... else ...` | `then`, `else` |
| `while cond do ...`, `for x <- xs do ...` | `do` |
| `for ... yield ...` | `yield` |
| `x match` followed by `case ...` | `match` |
| `class A:`, `object B:`, `trait C:`, `enum D:` | `:` at the end of the line |
| `xs.map: x =>` | `:` before a lambda argument |

**`end` markers** close a block explicitly. They are optional, and useful when a block is long:

```scala
def classify(numbers: List[Int]): String =
  ...
  if total > 0 then
    ...
  end if          // must line up with the `if`
end classify      // must line up with the `def`
```

Valid forms include `end if`, `end match`, `end for`, `end while`, `end <methodName>` and `end <ClassName>`. A wrongly placed `end` is a compile error, which is a quick way to catch indentation mistakes.

---

## 2. Operators (02_Operators)

Operators are **ordinary methods** with symbolic names: `a + b` is `a.+(b)`.

| Definition | Lets you write |
|---|---|
| `def +(other: Vec): Vec` | `a + b` |
| `def *(k: Double): Vec` | `a * 2` |
| `def unary_- : Vec` | `-a` (note the space before `:`) |
| `infix def dot(other: Vec)` | `a dot b`: an alphabetic method used like an operator |
| `@targetName("cross") def ><(...)` | `a >< b`, compiled under the readable JVM name `cross` |

Use symbolic operators only where the meaning is obvious (maths, collections). ZIO uses a few: `*>` (then), `<*` (then, keep left), `++` and `>>>` (layers), `@@` (aspects / middleware).

---

## 3. `apply` and `update` (03_ApplyUpdate)

| You write | The compiler calls |
|---|---|
| `grid(1, 0)` | `grid.apply(1, 0)` |
| `grid(1, 0) = '#'` | `grid.update(1, 0, '#')` |

This is how `list(i)`, `map(key)`, `array(i) = x` and `Temperature(30)` (a companion `apply`) all work.

---

## 4. `export` (04_Export)

```scala
class Office:
  private val printer = Printer()
  export printer.{print, status as printerStatus}
```

`export` creates **forwarding methods**: `office.print("x")` calls `printer.print("x")`. You get the convenience of inheritance (methods appear on `Office`) while keeping composition (`Office` **has** a printer; it is not one). `as` renames a forwarded member.

---

## 5. `inline` (05_Inline)

| Form | Effect |
|---|---|
| `inline val Debug = false` | a compile-time constant |
| `inline def debug(...)` | the body is **copied into each call site** at compile time |
| `inline if Debug then ... else ()` | the condition is decided at compile time; the unused branch is removed |
| `inline message: String` (parameter) | the argument expression is copied in rather than evaluated first |

With `Debug = false`, `debug("...")` produces **no code at all**. Mostly used by library authors; good to recognise when reading.

---

## 6. Imports and literals (06_Imports)

| Form | Meaning |
|---|---|
| `import java.time.LocalDate` | one name |
| `import java.time.{LocalDate, Duration}` | several names from one package |
| `import java.time.{Duration as JavaDuration}` | rename on import (avoids clashing with `zio.Duration`) |
| `import scala.collection.mutable as mutableCollections` | rename a whole package |
| `import scala.math.*` | everything (wildcard) |
| `import Show.given` | the givens (folder 07); `*` does not include them |

Imports can appear anywhere: at the top of a file, or inside a method or block.

Literal tricks:
- `1_000_000`: underscores for readability
- `0xFF`: a hexadecimal number
- `"%05d".format(42)` gives `00042`

---

## 7. Java interop (07_JavaInterop)

- **Java classes** are used directly, also without `new`: `java.util.ArrayList[String]()`.
- **Collections**: `import scala.jdk.CollectionConverters.*` adds `.asScala` (Java to Scala) and `.asJava` (Scala to Java).
- **Nullable results**: Java methods may return `null`. Wrap them: `Option(System.getenv("X"))` gives `None` for null.
- **Resources**: `Using(resource)(use)` closes the resource afterwards, even on failure, and returns a `Try`. ZIO's equivalent is `acquireRelease` (folder 09).

---

## 8. Assertions (08_Assertions)

| Tool | Throws | Use it for |
|---|---|---|
| `assert(cond, msg)` | `AssertionError` | things that must be true inside **your** code (an invariant) |
| `require(cond, msg)` | `IllegalArgumentException` | checking **arguments** given by a caller |
| `???` | `NotImplementedError` | a placeholder for code you haven't written yet; it compiles because its type is `Nothing` |

One-line catch syntax: `try ... catch case e: SomeException => ...`.

`Random(seed = 42)` produces the same numbers every run: reproducible output. `seed = 42` is a named argument (folder 02).

---

## 9. `@main` with arguments (09_MainArguments)

```scala
@main def run(name: String, times: Int): Unit = ...
```

Command-line arguments are **parsed into the declared types**. Pass them after `--`:

```bash
scala-cli run . -M extras.mainargs.run -- Ani 3
```

A missing argument, or `"abc"` for `times`, produces an error message instead of a crash.

---

## Takeaways

1. Indentation defines blocks; `end` markers make long ones readable.
2. Operators, `apply`, `update` and `export` are sugar for ordinary method calls.
3. Rename imports with `as` to avoid name clashes (common with `zio.Duration` / `java.time.Duration`).
4. At Java boundaries: `Option(...)` for nulls, `.asScala` for collections, `Using` for resources.
