# scala-zio: Scala 3 + ZIO, focused on code architecture

Small runnable files for reviewing **Scala 3** syntax and ZIO, building toward one goal: structuring an app in clean layers.

- Each folder is one topic, and each file inside it covers one sub-topic.
- Every file can be run on its own and prints labelled sections, so you can match the output to the code.
- Most lines have a comment showing what they print.

The code is Scala 3 only: indentation syntax, `enum`, `given` / `using`, `extension`, opaque types, `export`, and fewer braces. Complex concurrency (fibers, STM, queues, streams) is left out on purpose.

Everything builds with **scala-cli** (no sbt). Dependencies are listed in [`project.scala`](project.scala).

## Reading guide

Every folder has a **`CONCEPTS.md`** that explains what is new in it: each syntax and idea, in the order you meet it in the files, with tables of what each operator does. Read it before (or next to) the code.

The two architecture folders, [`10_layers`](10_layers) and [`11_architecture`](11_architecture), also have an **`ARCHITECTURE.md`**. It covers:
- what each file is for
- which file depends on which
- how a request or program flows through them
- how to add a feature

## Conventions

Every file follows the same shape:

```scala
// Strings: interpolation, multi-line text, everyday methods.   <- what the file shows
// Run: scala-cli run . -M basics.strings.run                    <- how to run it
package basics.strings                                           <- its own package

def section(title: String): Unit = ...   // the header printer, copied into every file

def someHelper(...) = ...                // the definitions being demonstrated

@main def run(): Unit =                  // the entry point
  section("interpolators")
  println(...)
```

- **One package per file**, named `<folder>.<topic>`. Because each file has its own package, every entry point can simply be called `run` without clashing.
- **Scala files** use `@main def run()`. Their main class is `<package>.run`.
- **ZIO files** use `object Main extends ZIOAppDefault` with `def run = ...`. Their main class is `<package>.Main`.
- **No shared helper file**: `section(...)` is copied into every file, so each file reads on its own.
- **Folder numbers** only set the reading order. The package name drops them (`01_basics/` → `basics`).

## Running

```bash
cd scala-zio
scala-cli run . -M basics.strings.run      # one Scala demo
scala-cli run . -M effects.errors.Main     # one ZIO demo
scala-cli run . -M todo.cli.Main           # the architecture demo (console)
scala-cli run . -M todo.http.Main          # the architecture demo (REST API on :8081)
scala-cli test .                           # every test spec
scala-cli repl .                           # REPL with ZIO on the classpath
```

`-M` is short for `--main-class`. Run `scala-cli run .` without `-M` to list every available main. The main class is always the `package` line plus `.run` or `.Main`.

## Part 1: the language (Scala 3)

| Folder | Files (package = `folder.file`) | Covers |
|---|---|---|
| [`01_basics`](01_basics) | `variables`, `types`, `strings`, `controlflow`, `tuples`, `options` | `val` / `var` / `lazy val`, basic types and conversions, `==` vs `eq`, interpolators, `if` / `match` / blocks as expressions, `for … do` / `for … yield`, tuples, `Option` |
| [`02_functions`](02_functions) | `methods`, `lambdas`, `higherorder`, `currying`, `byname`, `recursion`, `partial` | default and named args, varargs, lambdas and `_`, fewer-braces lambdas (`.map: x =>`), polymorphic functions, `andThen` / `compose`, currying, by-name params, `@tailrec`, `PartialFunction` |
| [`03_collections`](03_collections) | `kinds`, `lists`, `mapfilterfold`, `searchsortgroup`, `setsandmaps`, `forcomprehensions`, `lazycollections`, `mutable` | List / Vector / Set / Map / Array, `::` patterns, map / filter / flatMap / fold / scan, sort / group / partition / zip, for-comprehension desugaring, `LazyList`, mutable buffers |
| [`04_oop`](04_oop) | `classes`, `objects`, `traits`, `inheritance`, `traitcomposition`, `caseclasses` | constructors and fields, setters, singletons and companions, traits and mixins (`extends A, B`), trait parameters, `protected` / `final` / `super`, stackable traits, self types, case classes and `copy` |
| [`05_patterns`](05_patterns) | `enums`, `recursiveenum`, `sealedtraits`, `forms`, `extractors`, `optioneither`, `tryexceptions` | `enum` (simple, parameterized, ADT, generic, recursive), sealed traits, every pattern form, `unapply`, regex patterns, `Option` / `Either` / `Try`, **error enums** |
| [`06_typesystem`](06_typesystem) | `generics`, `variance`, `bounds`, `opaquetypes`, `unions`, `higherkinded`, `matchtypes` | generics, `+A` / `-A`, `<:` / `>:`, aliases vs **opaque types**, union `\|` / intersection `&` / literal types, `F[_]`, type lambdas `=>>`, match types, `Nothing` |
| [`07_givens`](07_givens) | `extensions`, `typeclasses`, `monoid`, `importing`, `derivation`, `contextfunctions` | `extension`, type classes, `given` / `using`, context bounds, `summon`, `import X.given`, `derives`, `Conversion`, context functions `?=>` |
| [`08_extras`](08_extras) | `endmarkers`, `operators`, `applyupdate`, `exports`, `inlining`, `imports`, `javainterop`, `assertions`, `mainargs` | indentation and `end` markers, symbolic and `infix` methods, `apply` / `update`, `export`, `inline`, import renaming (`as`), Java interop, `Using`, `assert` / `require` / `???`, `@main` with arguments |

`extras.mainargs` needs arguments: `scala-cli run . -M extras.mainargs.run -- Ani 3`.

## Part 2: ZIO and architecture

| Folder | Main class(es) | Covers |
|---|---|---|
| [`09_effects`](09_effects) | `effects.creating.Main`, `effects.composing.Main`, `effects.errors.Main`, `effects.defects.Main`, `effects.resources.Main`, `effects.clocklogging.Main` | `ZIO[R, E, A]`, creating and composing effects, **typed errors**, `retry`, **defects** and `Exit`, resources (`acquireRelease` / `scoped` / `ensuring`), `Clock`, logging |
| [`10_layers`](10_layers) | `layers.Main` | **the service pattern** (trait, implementation, `ZLayer`), one service per file, `fromFunction` / `fromZIO` / `scoped` / `derive`, `.provide`, `++` and `>>>`, swapping an implementation, `provideSome`, `ZIO.config` |
| [`11_architecture`](11_architecture) | `todo.cli.Main`, `todo.http.Main` | **a layered app in real folders**: `domain/`, `repository/`, `service/`, plus two presentations (`cli/` and `http/`) on the same service |
| [`test`](test) | `scala-cli test .` | `ziotest/`: assertions, failures, aspects, `TestClock` / `TestConsole`, property tests. `todo/`: **one spec per layer** (domain, service, HTTP) |

Suggested order: 01 → 08 for the language, then 09 → 11 and the tests. After that, open [`../uas/`](../uas): it's the same architecture as folder 11, backed by a database, authentication and middleware.

## The architecture in folder 11

```
11_architecture/
├── domain/                     package todo.domain       data + rules, imports nothing else
│   ├── TodoId.scala            opaque value object
│   ├── Title.scala             opaque value object + smart constructor
│   ├── TodoStatus.scala
│   ├── Todo.scala              entity with its rule (complete)
│   └── TodoError.scala         every expected failure
├── repository/                 package todo.repository   storage
│   ├── TodoRepository.scala    the contract (trait)
│   └── InMemoryTodoRepository.scala
├── service/                    package todo.service      use cases: validate → load → rule → save
│   ├── TodoService.scala       the contract (trait)
│   └── TodoServiceLive.scala
├── cli/                        package todo.cli          presentation #1: console
│   ├── Format.scala            error → message, todo → line
│   └── Main.scala
└── http/                       package todo.http         presentation #2: REST API
    ├── Dtos.scala              JSON shapes, separate from the domain
    ├── Responses.scala         error → status code
    ├── TodoRoutes.scala
    └── Main.scala
```

Dependencies point **down** only: `cli` / `http` → `service` → `repository` → `domain`.

| Idea | Where to see it |
|---|---|
| Dependencies point down only | the `import` lines at the top of each file |
| Invalid data can't exist | `Title.from` (smart constructor) and the `opaque type`s |
| Business rules live in the domain | `Todo.complete` |
| Errors are typed values, not exceptions | `enum TodoError` and `IO[TodoError, Todo]` |
| Code depends on traits, not classes | `TodoService`, `TodoRepository` |
| Wiring happens in one place | `.provide(...)` in `cli/Main.scala` and `http/Main.scala` |
| The API shape is separate from the domain | `TodoDto.from` in `http/Dtos.scala` |
| Each layer is tested alone | `test/todo/DomainSpec`, `ServiceSpec`, `HttpSpec` |

## One-screen cheat sheet

```scala
// values & functions
val x = 1
lazy val z = expensive()
def f(a: Int, b: Int = 0): Int = a + b
val g: Int => Int = _ * 2
List(1, 2).map: n =>          // fewer braces
  n * 10

// data
case class User(name: String, age: Int)
enum Role:
  case Admin, Member
enum Shape:
  case Circle(r: Double)
  case Square(s: Double)
opaque type Email = String     // a String at runtime, its own type at compile time

// matching
x match
  case 0          => "zero"
  case n if n > 0 => "positive"
  case _          => "negative"

// type classes
trait Show[A]:
  def show(a: A): String
given Show[Int] with
  def show(a: Int) = a.toString
def p[A: Show](a: A) = summon[Show[A]].show(a)
extension (s: String) def shout = s.toUpperCase

// ZIO service pattern
trait Repo:
  def find(id: Int): UIO[Option[User]]
final class Service(repo: Repo):
  def get(id: Int): IO[AppError, User] = repo.find(id).someOrFail(AppError.NotFound(id))
object Service:
  val layer: URLayer[Repo, Service] = ZLayer.fromFunction(Service(_))

program.provide(Service.layer, InMemoryRepo.layer)
```
