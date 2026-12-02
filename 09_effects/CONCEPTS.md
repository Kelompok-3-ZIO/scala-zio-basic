# 09 effects: concepts

This is where ZIO starts. The key idea: a ZIO value is a **description** of a program, not the running program. You build bigger descriptions from smaller ones, and the ZIO runtime executes the final one, once, at the edge of your app.

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Creating.scala` | `effects.creating.Main` | `ZIO[R, E, A]`, type aliases, constructors, `ZIOAppDefault`, `*>`, `.either` |
| `02_Composing.scala` | `effects.composing.Main` | `map`, `flatMap`, `zip`, `as`, `tap`, `foreach`, `collectAll`, `when`, `iterate` |
| `03_TypedErrors.scala` | `effects.errors.Main` | `catchAll`, `orElse`, `fold`, `either`, `option`, `mapError`, `tapError`, `retry`, `Ref` |
| `04_Defects.scala` | `effects.defects.Main` | errors vs defects, `orDie`, `die`, `catchAllDefect`, `refineToOrDie`, `Exit` |
| `05_Resources.scala` | `effects.resources.Main` | `acquireRelease`, `Scope`, `ZIO.scoped`, `ensuring` |
| `06_ClockAndLogging.scala` | `effects.clocklogging.Main` | `Clock`, `ZIO.logInfo`, `logAnnotate` |

---

## 1. `ZIO[R, E, A]`

```
ZIO[R, E, A]
    │  │  └── A: the value it produces on success
    │  └───── E: the error it can fail with (a TYPED, expected failure)
    └──────── R: what it needs from the environment (services, see folder 10)
```

Read it as: "a program that, given an `R`, will either fail with an `E` or succeed with an `A`".

| Alias | Expands to | Meaning |
|---|---|---|
| `UIO[A]` | `ZIO[Any, Nothing, A]` | needs nothing, **cannot fail** |
| `IO[E, A]` | `ZIO[Any, E, A]` | needs nothing, may fail with E |
| `Task[A]` | `ZIO[Any, Throwable, A]` | may throw (wrapping Java / legacy code) |
| `URIO[R, A]` | `ZIO[R, Nothing, A]` | needs R, cannot fail |
| `RIO[R, A]` | `ZIO[R, Throwable, A]` | needs R, may throw |

`Any` as `R` means "needs nothing". `Nothing` as `E` means "cannot fail" (folder 06).

### Why "a description"?

```scala
val printing = Console.printLine("hi")   // nothing is printed here
printing *> printing                     // still nothing: a description of "print twice"
```

The printing happens only when the runtime **runs** the final effect. That is why:
- effects can be stored, passed around, retried, timed out and combined like any value
- running an effect twice performs it twice (unlike a `val` holding a result)

### The entry point

```scala
object Main extends ZIOAppDefault:
  def run = ...   // the one effect the runtime executes
```

`ZIOAppDefault` provides a `main` method that runs `run`. If `run` fails, the error is printed and the exit code is non-zero.

---

## 2. Creating effects (01_Creating)

| Constructor | From | Result type |
|---|---|---|
| `ZIO.succeed(x)` | a value or side effect that cannot fail | `UIO[A]` |
| `ZIO.fail(e)` | an error value | `IO[E, Nothing]` |
| `ZIO.attempt(code)` | code that may **throw** | `Task[A]` |
| `ZIO.fromOption(opt)` | `Option` | fails with `None` |
| `ZIO.fromEither(either)` | `Either` | `Left` becomes a failure |
| `ZIO.fromTry(tryValue)` | `Try` | `Failure` becomes a failure |
| `Console.printLine(s)` | console output | `IO[IOException, Unit]` |

The argument of `ZIO.succeed` / `ZIO.attempt` is **by-name** (folder 02), so the code inside runs only when the effect runs.

**for-comprehensions** chain effects in order. Each `<-` means "run this effect and name its result":

```scala
for
  a <- pure
  b <- risky          // if this fails, the rest is skipped and the whole effect fails
  _ <- Console.printLine(s"$a $b")
yield ()
```

It is the same `flatMap` / `map` sugar as for `List` and `Either` (folder 03).

- `a *> b`: run `a`, then `b`, and keep `b`'s result (`a.flatMap(_ => b)`).
- `effect.either`: turns `IO[E, A]` into `UIO[Either[E, A]]`, so the failure becomes a value.

---

## 3. Composing (02_Composing)

| Operator | Does | Example result |
|---|---|---|
| `map(f)` | transform the success value | `"zio"` becomes `"ZIO"` |
| `flatMap(f)` | next effect depends on the value (what `<-` does) | |
| `zip(other)` | run both, pair the results | `(1, "one")` |
| `zipWith(other)(f)` | run both, combine the results | `3` |
| `as(x)` | replace the result | `"done"` |
| `tap(f)` | run a side effect with the value, **keep** the value | |
| `ZIO.foreach(list)(f)` | an effect per element, collecting the results (like `map` for effects) | `List(1, 4, 9)` |
| `ZIO.collectAll(list)` | run a list of effects | `List("a", "b")` |
| `ZIO.when(cond)(effect)` | run only if `cond`; the result is an `Option` | `Some("big sum")` |
| `ZIO.unless(cond)(effect)` | the opposite of `when` | `None` |
| `ZIO.iterate(start)(cont)(body)` | a loop: repeat `body` while `cont` is true | `128` |

---

## 4. Typed errors (03_TypedErrors)

An **error** is an **expected** failure that is part of the domain ("user not found", "invalid title"). It appears in the `E` type, so the compiler forces you to handle it or pass it on.

```scala
enum AppError:
  case NotFound(id: Int)
  case Invalid(reason: String)

def findUser(id: Int): IO[AppError, String]
```

| Operator | Turns `IO[AppError, String]` into | Use when |
|---|---|---|
| `catchAll(e => fallback)` | `UIO[String]` | handle **every** error |
| `catchSome { case NotFound(_) => ... }` | still `IO[AppError, String]` | handle **some** errors (a partial function) |
| `orElse(other)` | the other effect's type | try something else on failure |
| `orElseSucceed(x)` | `UIO[String]` | default value on failure |
| `fold(onError, onSuccess)` | `UIO[B]` | turn both sides into one value |
| `either` | `UIO[Either[AppError, String]]` | inspect the failure as data |
| `option` | `UIO[Option[String]]` | ignore *why* it failed |
| `mapError(f)` | `IO[NewError, String]` | translate the error to another type (e.g. domain to HTTP) |
| `merge` | `UIO[String]` | when E and A are the same type |
| `tapError(f)` | unchanged | log the error, keep failing |
| `ignore` | `UIO[Unit]` | drop both result and error |
| `flip` | `IO[String, AppError]` | swap error and success (handy in tests) |
| `retry(schedule)` | unchanged | try again; `Schedule.recurs(5)` = up to 5 more times |

**`Ref`**: `Ref.make(0)` creates a mutable cell that is safe to use from effects. `updateAndGet(_ + 1)` changes it and returns the new value. The retry demo uses one to count attempts. Folder 10 uses Refs as in-memory storage.

**`=` inside a for-comprehension** (`flaky = ...`) binds a plain value **without running** anything. Here it names an effect to use on the next line.

---

## 5. Defects (04_Defects)

|  | Error (`E`) | Defect |
|---|---|---|
| Meaning | expected, part of the domain | a **bug** or something unrecoverable |
| In the type? | yes | no |
| Example | `NotFound(id)` | a `NullPointerException`, an impossible state, the database being down |
| Who handles it | the caller, usually | the edge of the app (log it, return 500) |

| Operator | Does |
|---|---|
| `effect.orDie` | "if this fails, it's a bug": the error becomes a defect and **disappears from the type** (`Task[Int]` becomes `UIO[Int]`) |
| `ZIO.die(throwable)` | fail with a defect directly |
| `catchAllDefect(f)` | recover from defects (rare; mostly in middleware) |
| `refineToOrDie[ArithmeticException]` | keep this one error type, and turn every other Throwable into a defect |
| `effect.exit` | the outcome as a value: `Exit.Success(value)` or `Exit.Failure(cause)` |

A `Cause` holds the full story of a failure (errors, defects, interruptions). `cause.failureOption` extracts the typed error, if there is one.

The `uas` repositories use `.orDie` on database calls: an SQL error is not something the user can fix, so it should not be in `E`.

---

## 6. Resources (05_Resources)

```scala
def openFile(name: String): ZIO[Scope, Nothing, String] =
  ZIO.acquireRelease(open)(close)
```

- `acquireRelease(acquire)(release)` registers `release` to run **whenever** the resource is done: on success, failure or interruption.
- The `Scope` in the `R` type means "this needs a scope to attach its cleanup to".
- `ZIO.scoped { ... }` provides that scope. When the block ends, it releases everything opened inside, **in reverse order** (b closes before a).
- `effect.ensuring(finalizer)` runs a finalizer after the effect, whatever happened.

In folder 10, `ZLayer.scoped` uses the same mechanism: the database is opened when the app starts and closed when it stops.

---

## 7. Clock and logging (06_ClockAndLogging)

- Read the time through **`Clock`** (`Clock.currentDateTime`, `Clock.instant`), not `java.time.Instant.now()`. In tests, ZIO replaces the clock with `TestClock`, so tests can set the time (see `test/ziotest/TestServicesSpec`).
- **Logging** is built in: `ZIO.logInfo("...")`, `ZIO.logWarning`, `ZIO.logError`.
- `ZIO.logAnnotate("user", "ani")(effect)` attaches `user=ani` to every log line produced inside `effect`.

---

## Takeaways

1. `ZIO[R, E, A]` = needs R, fails with E, succeeds with A. The aliases (`UIO`, `IO`, `Task`) just fix some of the three.
2. Effects are descriptions; a for-comprehension sequences them; nothing runs until `Main.run`.
3. **Errors** are expected and typed; handle them with `catchAll` / `fold` / `either` / `mapError`. **Defects** are bugs; use `orDie` and handle them at the edge.
4. Anything that must be cleaned up goes through `acquireRelease` + `scoped`.
