# 10 layers: architecture

This folder is **one package, `layers`, split across six files**: one file per service, plus the program and the wiring. Files in the same package see each other without imports, so the split is only for readability.

Concepts and syntax are explained in [`CONCEPTS.md`](CONCEPTS.md); this document is about **how the pieces fit together**.

## Files and their roles

```
10_layers/                 package layers
├── UserRepo.scala         service: storage            trait UserRepo + InMemoryUserRepo + layer
├── Notifier.scala         service: messaging          trait Notifier + ConsoleNotifier / RecordingNotifier
│                                                       + NotifierConfig (+ layer)
├── UserService.scala      service: business logic     UserService(repo, notifier) + layer / derived
├── Database.scala         service: a resource         trait Database + FakeDatabase + scoped layer
├── Program.scala          the program + a hand-wired layer (manualUserService)
└── Main.scala             the entry point: wires layers to the program in four ways
```

| Role | File | Knows about |
|---|---|---|
| leaf service | `UserRepo.scala`, `Database.scala` | nothing else in the folder |
| configured service | `Notifier.scala` | its own config |
| composite service | `UserService.scala` | the **traits** `UserRepo` and `Notifier` (never their implementations) |
| program | `Program.scala` | the services it uses: `UserService`, `Database` |
| composition root | `Main.scala` | **every** concrete layer; this is the only file that picks implementations |

## Dependency graph

What each layer needs (arrows point from provider to consumer):

```
NotifierConfig.layer ──► ConsoleNotifier.layer ──┐
                                                  ├──► UserService.layer ──┐
InMemoryUserRepo.layer ──────────────────────────┘                        ├──► program
                                                                           │
Database.layer ────────────────────────────────────────────────────────────┘
```

The same graph written as types:

```
NotifierConfig                      : ULayer[NotifierConfig]
ConsoleNotifier.layer               : URLayer[NotifierConfig, Notifier]
InMemoryUserRepo.layer              : ULayer[UserRepo]
UserService.layer                   : URLayer[UserRepo & Notifier, UserService]
Database.layer                      : ULayer[Database]
program                             : ZIO[UserService & Database, String, Unit]
```

`.provide` reads exactly these types to build the graph. If an arrow is missing, for example if you forget `NotifierConfig.layer`, the compiler says that `ConsoleNotifier.layer` needs a `NotifierConfig`.

## The rule: depend on traits, construct in one place

```
      UserService ── depends on ──► UserRepo (trait)  ◄── implements ── InMemoryUserRepo
                   └─ depends on ──► Notifier (trait) ◄── implements ── ConsoleNotifier, RecordingNotifier
```

- `UserService` holds a `UserRepo` and a `Notifier`; it has **no idea** which class is behind them.
- Only `Main.scala` mentions `InMemoryUserRepo`, `ConsoleNotifier` or `RecordingNotifier` by name.
- So swapping the console notifier for a recording one (section 3 of `Main`) is a one-line change in `Main`, and no service is touched.

## The four wirings in `Main`

| Section | Wiring | When to use this style |
|---|---|---|
| 1. `provide` | a flat list of layers; the macro builds the graph | **the default**: what `uas/src/Main.scala` does |
| 2. manual `++` / `>>>` | `manualUserService` built by hand in `Program.scala` | to package a group of layers as one reusable layer |
| 3. swap an implementation | `ZLayer.succeed[Notifier](RecordingNotifier(sent))` + `UserService.derived` | tests, or choosing an implementation by config |
| 4. `provideSome` | provide `UserService` now, `Database` later | when part of the environment comes from somewhere else (e.g. per request) |

## Lifecycle: what gets created when

Running `scala-cli run . -M layers.Main` prints:

```
── provide: automatic wiring ...
  [db] connection opened          ◄ Database.layer acquired when this .provide starts
  [notify] welcome budi
  [notify] welcome cici
  duplicate -> Left(id 1 already taken by ani)
  db -> result of 'SELECT 1'
  [db] connection closed          ◄ released when the provided program finishes
── manual composition ...
  [db] connection opened          ◄ a NEW database, and a NEW repository
  ...
```

Two things to notice:

1. **Each `.provide` builds its own services.** Every section starts with a fresh `InMemoryUserRepo` that contains only `ani`. That's why registering `budi` succeeds in every section, instead of failing as "already taken".
2. **A scoped layer lives exactly as long as the program it was provided to.** The database opens before the program runs and closes right after, even if the program fails.

In a real app there is **one** `.provide` in `Main`, so every service is built once at startup and shared by the whole app. Within a single `.provide`, a layer used by two consumers is built only once, too.

## How to extend this folder

**Add a new service**, for example an `AuditLog` that `UserService` should call:

1. Create `AuditLog.scala` with the trait `AuditLog`, an implementation class, and `object ... { val layer = ... }`.
2. Add an `audit: AuditLog` constructor parameter to `UserService`. `UserService.layer` (via `fromFunction(UserService.apply)`) now needs `UserRepo & Notifier & AuditLog` automatically.
3. Add the new layer to the `.provide(...)` lists in `Main.scala`. If you forget, the compile error tells you exactly where.

**Replace an implementation**, for example a database-backed `UserRepo`:

1. Write `final class SqlUserRepo(...) extends UserRepo` with its own layer.
2. In `Main.scala`, replace `InMemoryUserRepo.layer` with `SqlUserRepo.layer`. Nothing else changes.

This is exactly how `uas` is built: `UserRepository` is a trait in `src/repository/`, `QuillUserRepository` is the SQLite implementation in `src/repository/sqlite/`, and `src/Main.scala` is the only place that names it.
