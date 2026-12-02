# 10 layers: concepts

This folder answers one question: **how does a piece of code get the services it needs** (a repository, a notifier, a database) without creating them itself? ZIO's answer is the `R` in `ZIO[R, E, A]` plus **`ZLayer`**s that build what `R` asks for.

Read [`ARCHITECTURE.md`](ARCHITECTURE.md) for how the files fit together. This document explains the new **syntax and ideas**, roughly in the order you meet them.

| File | What it introduces |
|---|---|
| `UserRepo.scala` | the service pattern (trait + implementation + layer), `Ref`, `ZLayer.fromZIO`, `ULayer` |
| `Notifier.scala` | `ZLayer.succeed`, `ZLayer.fromFunction`, `URLayer`, two implementations of one trait |
| `UserService.scala` | a service built from other services, `ZLayer.fromFunction(X.apply)`, `ZLayer.derive`, `effect.when` |
| `Database.scala` | `ZLayer.scoped`: a resource with a lifetime |
| `Program.scala` | `ZIO.service`, `ZIO.serviceWithZIO`, `R = A & B`, composing layers with `++` and `>>>` |
| `Main.scala` | `.provide`, `.provideSome`, `ZIO.config` |

Run: `scala-cli run . -M layers.Main`

---

## 1. The problem: dependencies

`UserService.register` needs a place to store users and a way to send messages. It could create them itself (`new InMemoryUserRepo(...)`), but then:
- you could never swap in a real database or a test double
- every class would need to know how to build every other class

Instead, **dependencies come in through the constructor**, and something else (the layers) builds and connects everything. This is called **dependency injection**.

---

## 2. The service pattern

Every service in this folder (and in `11_architecture` and `uas`) has the same three parts:

```scala
// 1. trait: WHAT the service can do (the contract)
trait UserRepo:
  def find(id: Int): UIO[Option[String]]
  def save(id: Int, name: String): UIO[Unit]

// 2. class: HOW one implementation does it; its dependencies are constructor parameters
final case class InMemoryUserRepo(store: Ref[Map[Int, String]]) extends UserRepo:
  def find(id: Int) = store.get.map(_.get(id))
  def save(id: Int, name: String) = store.update(_ + (id -> name))

// 3. layer: the RECIPE to build it, in the companion object
object InMemoryUserRepo:
  val layer: ULayer[UserRepo] = ZLayer.fromZIO(Ref.make(Map(1 -> "ani")).map(InMemoryUserRepo(_)))
```

Notice the layer's type says it provides a `UserRepo` (the **trait**), not an `InMemoryUserRepo`. Code that uses it never learns which implementation it got.

**`Ref[A]`** is ZIO's mutable variable:
- `Ref.make(initial)` creates one; creating it is itself an effect.
- `get` reads it, `update(f)` changes it, and `updateAndGet(f)` changes it and returns the new value.

That's why the layer uses `fromZIO`: building the service requires running an effect.

---

## 3. Reading layer types

`ZLayer[RIn, E, ROut]` = "**needs** `RIn`, may **fail** with `E`, **provides** `ROut`".

| Alias | Expands to | Read as |
|---|---|---|
| `ULayer[B]` | `ZLayer[Any, Nothing, B]` | needs nothing, provides B |
| `URLayer[A, B]` | `ZLayer[A, Nothing, B]` | needs A, provides B |
| `Layer[E, B]` | `ZLayer[Any, E, B]` | needs nothing, may fail, provides B |

Examples from this folder:

| Value | Type | Meaning |
|---|---|---|
| `NotifierConfig.layer` | `ULayer[NotifierConfig]` | provides config, needs nothing |
| `InMemoryUserRepo.layer` | `ULayer[UserRepo]` | provides a repo, needs nothing |
| `ConsoleNotifier.layer` | `URLayer[NotifierConfig, Notifier]` | needs config, provides a notifier |
| `UserService.layer` | `URLayer[UserRepo & Notifier, UserService]` | needs **both** (`&`, folder 06), provides the service |
| `Database.layer` | `ULayer[Database]` | provides a database, opened and closed around its use |

---

## 4. Ways to build a layer

| Constructor | Use when | Example |
|---|---|---|
| `ZLayer.succeed(value)` | you already have the value | `ZLayer.succeed(NotifierConfig("[notify]"))` |
| `ZLayer.fromFunction(f)` | the service is just "a constructor applied to other services" | `ZLayer.fromFunction(ConsoleNotifier(_))` |
| `ZLayer.fromZIO(effect)` | building it requires an effect (making a `Ref`, reading config) | `ZLayer.fromZIO(Ref.make(...).map(...))` |
| `ZLayer.scoped(effect)` | it holds a resource that must be **released** | `ZLayer.scoped(ZIO.acquireRelease(open)(close))` |
| `ZLayer.derive[T]` | like `fromFunction`, but a macro reads `T`'s constructor for you | `ZLayer.derive[UserService]` |

**How `fromFunction` knows the inputs:** the function's **parameter types** become the layer's input.
- `ConsoleNotifier(_)` takes a `NotifierConfig`, so the layer needs a `NotifierConfig`.
- `UserService.apply` takes `(UserRepo, Notifier)`, so the layer needs `UserRepo & Notifier`.

`UserService.apply` is the case class's constructor written as a function. With two parameters you can't use the `X(_)` shorthand; `X(_, _)` would also work.

---

## 5. Using a service inside a program

| Syntax | Returns | Use when |
|---|---|---|
| `ZIO.service[UserService]` | `URIO[UserService, UserService]`, the service itself | you call several methods on it |
| `ZIO.serviceWithZIO[UserService](_.register(3, "cici"))` | the result of that one call | a single call |
| `ZIO.serviceWith[S](f)` | `f` applied to the service, when `f` is **not** an effect | reading a plain field |

Asking for a service **adds it to `R`**. That's why the program's type is:

```scala
val program: ZIO[UserService & Database, String, Unit]
```

The program says what it needs, but not how to build it. It cannot run until both are provided; forgetting one is a **compile error**.

**`effect.when(condition)`**: `ZIO.fail(...).when(existing.isDefined)` runs the failure only if the condition is true. It is the method form of `ZIO.when(cond)(effect)` from folder 09.

---

## 6. Composing layers by hand: `++` and `>>>`

| Operator | Read as | Types |
|---|---|---|
| `a ++ b` | "a **and** b, side by side" | `ULayer[A] ++ ULayer[B]` gives `ULayer[A & B]` |
| `a >>> b` | "feed a **into** b" | `ULayer[A] >>> URLayer[A, B]` gives `ULayer[B]` |

```scala
val notifier = NotifierConfig.layer >>> ConsoleNotifier.layer   // ULayer[Notifier]
(InMemoryUserRepo.layer ++ notifier) >>> UserService.layer      // ULayer[UserService]
```

Step by step:
1. config >>> notifier gives a Notifier
2. repo ++ notifier gives `UserRepo & Notifier`
3. that >>> UserService.layer gives a UserService

You rarely need this, because `.provide` does it for you, but it explains what `.provide` does.

---

## 7. Providing: `.provide` and `.provideSome`

```scala
program.provide(
  Database.layer,
  UserService.layer,
  ConsoleNotifier.layer,
  InMemoryUserRepo.layer,
  NotifierConfig.layer
)
```

- `.provide(layers*)` takes a flat list of layers **in any order**. A compile-time macro works out the `++` / `>>>` graph, and the result has `R = Any`, so it can run.
- The macro checks the wiring **at compile time**:
  - a missing layer is an error, and the message names which service needed it
  - two layers providing the same type is an error
  - a layer that is never used produces a warning
- `.provideSome[Database](manualUserService)` provides **part** of the environment, leaving `Database` for later. The result type is `ZIO[Database, String, Unit]`.

Each `.provide` **builds fresh services**. In `Main`, every section starts with a new repository containing only `ani`, and opens and closes its own database. See ARCHITECTURE.md for why that matters.

---

## 8. Swapping an implementation

```scala
ZLayer.succeed[Notifier](RecordingNotifier(sent))
```

Same program, different `Notifier`. Nothing in `UserService` or `program` changes. This is the payoff of depending on traits.

`[Notifier]` is written explicitly so the layer provides the **trait** type. Without it, it would provide `RecordingNotifier`, and `UserService.layer` (which asks for a `Notifier`) would not find it.

---

## 9. Configuration

```scala
ZIO.config(Config.string("HOME").withDefault("unknown"))
ZIO.config(Config.int("PORT").withDefault(8080))
```

`Config.string` / `Config.int` describe a value to read. By default they read **environment variables**, and the value is parsed into the type (`"8080"` becomes `8080`). `withDefault` is used when the variable is missing. `uas/src/config/AppConfig.scala` builds a whole config case class this way and exposes it as a layer.

---

## Takeaways

1. A service = **trait** + **class** (dependencies as constructor parameters) + **layer** (in the companion).
2. Programs ask for services with `ZIO.service` / `serviceWithZIO`; the requirements pile up in `R` as `A & B & ...`.
3. Layers are recipes: `succeed`, `fromFunction`, `fromZIO`, `scoped`. Composed with `++` / `>>>`, or automatically by `.provide`.
4. Wiring happens **once**, in `Main`. Swapping an implementation means changing one line there.
