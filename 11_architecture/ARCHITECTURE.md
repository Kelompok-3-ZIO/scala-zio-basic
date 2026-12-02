# 11 architecture: architecture

A todo app built in **layers**, each in its own folder and package, all under the root package `todo`. The same core (domain + repository + service) is served by **two** presentations: a console program and a REST API. Neither presentation required a change to the core.

Syntax and ideas are explained in [`CONCEPTS.md`](CONCEPTS.md). This document is about structure: what goes where, who may depend on whom, and how a request travels through the layers.

## Folder map

```
11_architecture/
├── domain/                        package todo.domain        WHAT the app is about
│   ├── TodoId.scala               opaque value object (an id)
│   ├── Title.scala                opaque value object + smart constructor (validation)
│   ├── TodoStatus.scala           enum Open | Done
│   ├── Todo.scala                 the entity + its rule: complete
│   └── TodoError.scala            every expected failure
│
├── repository/                    package todo.repository    WHERE data is kept
│   ├── TodoRepository.scala       port: the storage contract (trait)
│   └── InMemoryTodoRepository.scala   adapter: Ref-based implementation + layer
│
├── service/                       package todo.service       WHAT the app can DO
│   ├── TodoService.scala          the use-case contract (trait)
│   └── TodoServiceLive.scala      implementation + layer
│
├── cli/                           package todo.cli           presentation #1
│   ├── Format.scala               error → sentence, todo → line
│   └── Main.scala                 script of commands + wiring
│
└── http/                          package todo.http          presentation #2
    ├── Dtos.scala                 JSON shapes (TodoDto, CreateTodoDto, ErrorDto)
    ├── Responses.scala            JSON helper + error → status code
    ├── TodoRoutes.scala           endpoints
    └── Main.scala                 middleware + server + wiring
```

## The dependency rule

Each layer may import only from the layers **below** it:

```
            ┌───────────────┐        ┌───────────────┐
            │   todo.cli    │        │   todo.http   │       presentation
            └───────┬───────┘        └───────┬───────┘
                    └───────────┬────────────┘
                                ▼
                       ┌─────────────────┐
                       │  todo.service   │                   use cases
                       └────────┬────────┘
                                ▼
                       ┌─────────────────┐
                       │ todo.repository │                   storage
                       └────────┬────────┘
                                ▼
                       ┌─────────────────┐
                       │   todo.domain   │                   data + rules
                       └─────────────────┘
```

(Every layer may also use `todo.domain`, since its types are the shared vocabulary.)

You can check the rule by reading the `import` lines at the top of each file:

| Layer | Imports from | Must **not** import |
|---|---|---|
| `domain` | nothing (not even ZIO) | anything |
| `repository` | `domain`, `zio` | `service`, `cli`, `http` |
| `service` | `domain`, `repository` (the **trait** only), `zio` | `cli`, `http`, `InMemoryTodoRepository` |
| `cli` | `domain`, `service`, and in `Main` only, the concrete layers | `http` |
| `http` | `domain`, `service`, `zio-http`, `zio-schema`, and in `Main` only, the concrete layers | `cli` |

Why it matters:
- **Changes stay local.** Switching from in-memory to SQLite touches `repository/` and one line in `Main`. Changing JSON field names touches `http/Dtos.scala` only.
- **The core is reusable.** The HTTP API was added without editing `domain`, `repository` or `service`.
- **Each layer can be tested alone** (see "Testing" below).

## Responsibilities

| Layer | Responsible for | Example | Not responsible for |
|---|---|---|---|
| domain | valid data and business rules | `Title.from` rejects an empty title; `Todo.complete` rejects completing twice | storage, HTTP, printing |
| repository | storing and loading | `save`, `find`, `nextId` | deciding that "missing" is an error |
| service | orchestrating one use case | `complete` = load, apply rule, save; a missing todo becomes `NotFound` | how errors look to a user |
| presentation | input and output | parse `/todos/1`, decode JSON, choose 404 vs 409, print `[x] #1 ...` | business rules |
| `Main` (in each presentation) | choosing implementations and wiring them | `.provide(TodoServiceLive.layer, InMemoryTodoRepository.layer)` | anything else |

## A request, step by step

`POST /todos/1/complete` when todo 1 is already done:

```
HTTP request  POST /todos/1/complete
   │
   ▼  http/TodoRoutes        int("id") parses "1"; TodoId(1)
   │                         ZIO.serviceWithZIO[TodoService](_.complete(TodoId(1)))
   ▼  service/TodoServiceLive.complete
   │     find(id)            repo.find(id).someOrFail(NotFound(id))  → Todo(1, ..., Done)
   │     todo.complete       ── domain rule ──►  Left(AlreadyDone(1))
   │     ZIO.fromEither      → the effect fails with TodoError.AlreadyDone(TodoId(1))
   ▼  back in http/TodoRoutes
   │     .mapBoth(Responses.fromTodoError, ...)
   ▼  http/Responses.fromTodoError
         AlreadyDone(id)  →  409 Conflict  {"detail":"todo 1 is already done"}
```

The same failure through the CLI (`cli/Main.scala`):

```
attempt("complete #1 again")(service.complete(TodoId(1)))
   → the same service, the same AlreadyDone error
   → .fold(error => s"FAILED: ${message(error)}", ...)
   → "complete #1 again        FAILED: todo #1 is already done"
```

**One rule, one error value, two presentations.** The rule lives in exactly one place (`Todo.complete`); only the translation differs.

## How errors flow

```
domain     Title.from / Todo.complete   → Either[TodoError, _]
service    ZIO.fromEither, someOrFail   → IO[TodoError, _]          (typed, in the signature)
cli        message(error)               → text
http       Responses.fromTodoError      → 400 / 404 / 409 + ErrorDto JSON
```

Infrastructure problems that the user can't fix (for example a database being down in `uas`) are **not** `TodoError`s. They become defects via `.orDie` in the repository, and end up as 500 responses.

## Wiring (the composition root)

Both presentations have a `Main` that wires the **same** core layers:

```scala
// cli/Main.scala
program.provide(TodoServiceLive.layer, InMemoryTodoRepository.layer)

// http/Main.scala
Server.serve(app).provide(Server.defaultWithPort(8081), TodoServiceLive.layer, InMemoryTodoRepository.layer)
```

```
InMemoryTodoRepository.layer ──► TodoServiceLive.layer ──► program  (cli)
                                                       └─► routes   (http, with Server layer)
```

`Main` is the only file that names concrete classes. Everything else talks to traits.

## Testing

The layering decides how each part is tested (`test/todo/`):

| Spec | What's real | What's replaced | Needs |
|---|---|---|---|
| `DomainSpec` | `Title`, `Todo` | nothing | nothing: pure functions |
| `ServiceSpec` (1) | `TodoServiceLive` + `InMemoryTodoRepository` | nothing | layers, fresh per test |
| `ServiceSpec` (2) | `TodoServiceLive` | the repository → `AlwaysDoneRepository` stub | layers |
| `HttpSpec` | routes + service + in-memory repository | the network (requests run in-process) | layers |

## How to add a feature

Example: **delete a todo** (`DELETE /todos/:id`, and a CLI command).

| Step | Layer | Change |
|---|---|---|
| 1 | domain | add a rule if needed, e.g. a `TodoError.CannotDeleteDone` case. The compiler then points at every `match` that must handle it (`cli/Format.scala`, `http/Responses.scala`) |
| 2 | repository | add `def delete(id: TodoId): UIO[Unit]` to the trait, and implement it in `InMemoryTodoRepository` (and in the test stub) |
| 3 | service | add `def delete(id: TodoId): IO[TodoError, Unit]` to `TodoService`; implement it in `TodoServiceLive` (load → rule → `repo.delete`) |
| 4 | presentation | HTTP: add `Method.DELETE / "todos" / int("id") -> handler {...}`. CLI: add an `attempt(...)` line |
| 5 | tests | one test per layer you touched |

Work **from the inside out**: domain first, presentation last. Each step compiles on its own.

## From here to `uas`

`../uas` is this architecture at full size. The mapping:

| This folder | `uas/src/` | Added there |
|---|---|---|
| `domain/` | `domain/` | `Role`, `Permission`, `Rbac` rules |
| `repository/TodoRepository.scala` | `repository/UserRepository.scala`, `GradeRepository.scala` | |
| `repository/InMemoryTodoRepository.scala` | `repository/sqlite/Quill*Repository.scala` | a real SQLite database via Quill, `Rows.scala` |
| `service/` | `service/` | |
| `http/Dtos.scala`, `Responses.scala` | `http/Responses.scala` | |
| `http/TodoRoutes.scala` | `http/routes/*.scala`, `http/Api.scala` | routes split by feature, public vs secured |
| `@@ Middleware...` | `http/middleware/Auth.scala`, `AuditLog.scala` | JWT authentication, permission checks, audit log |
| — | `security/`, `config/` | password hashing, tokens, environment config |
| `http/Main.scala` | `Main.scala` | one composition root for everything |
