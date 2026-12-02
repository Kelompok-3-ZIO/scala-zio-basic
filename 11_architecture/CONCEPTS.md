# 11 architecture: concepts

This folder is a complete (small) todo app, organised in layers. It reuses almost everything from folders 01–10; the **new** material is:
- **design ideas**: value objects, smart constructors, entity rules, ports and adapters
- the **zio-http** and **zio-schema** syntax used to expose the app as a REST API

Read [`ARCHITECTURE.md`](ARCHITECTURE.md) for how the folders fit together. This document explains the ideas and syntax file by file, from the inside (domain) out (HTTP).

| Folder | Package | Run |
|---|---|---|
| `domain/` | `todo.domain` | (no entry point) |
| `repository/` | `todo.repository` | (no entry point) |
| `service/` | `todo.service` | (no entry point) |
| `cli/` | `todo.cli` | `scala-cli run . -M todo.cli.Main` |
| `http/` | `todo.http` | `scala-cli run . -M todo.http.Main` (port 8081) |

---

## 1. Domain: data and rules (`domain/`)

The domain imports **nothing**: no ZIO, no HTTP, no database. It is plain Scala, so it is easy to read and test.

### Value objects with opaque types (`TodoId.scala`, `Title.scala`)

```scala
opaque type TodoId = Int

object TodoId:
  def apply(n: Int): TodoId = n
  extension (id: TodoId) def value: Int = id
```

- A **value object** is a small type that wraps a primitive and gives it a meaning. A `TodoId` is not "any Int", so you can't pass a user id or a page number by mistake.
- `opaque type` (folder 06) makes this free at runtime: a `TodoId` **is** an `Int` in memory.
- A **top-level** opaque type is transparent only **inside its own file**. That's why `TodoId.scala` can turn an `Int` into a `TodoId`, but `Todo.scala` cannot.
- `TodoId(1)` creates one (the companion's `apply`), and `id.value` reads it back (an `extension`, folder 07).

### Smart constructors (`Title.scala`)

```scala
opaque type Title = String

object Title:
  def from(raw: String): Either[TodoError, Title] = ...   // the ONLY way to get a Title
  extension (title: Title) def text: String = title
```

- `Title` has **no `apply`**. Anyone who wants a `Title` must go through `Title.from`, which trims the text and rejects empty or too-long titles.
- So every `Title` anywhere in the program is valid. Later code never has to re-check. This is called "make illegal states unrepresentable".
- It returns `Either` (folder 05), not ZIO. Validation is pure logic and doesn't need effects.

### The entity and its rules (`Todo.scala`)

```scala
final case class Todo(id: TodoId, title: Title, status: TodoStatus):
  def complete: Either[TodoError, Todo] = ...
```

- An **entity** is a thing with an identity (`id`) that changes over time.
- Rules that only need the entity itself live **on it**, as methods. "A todo can only be completed once" is `Todo.complete`.
- Changes return a **new** `Todo` via `copy` (folder 04); nothing is mutated.

### Errors as a domain enum (`TodoError.scala`)

```scala
enum TodoError:
  case InvalidTitle(reason: String)
  case NotFound(id: TodoId)
  case AlreadyDone(id: TodoId)
```

Every **expected** failure, named in domain words, with no HTTP status codes. Each presentation layer translates it in its own way:
- the CLI turns it into a sentence
- HTTP turns it into a status code

---

## 2. Repository: storage behind a trait (`repository/`)

### Port and adapter

| File | Role | Also called |
|---|---|---|
| `TodoRepository.scala` | the trait: **what** storage must offer (`nextId`, `find`, `save`, `all`) | the **port** |
| `InMemoryTodoRepository.scala` | one implementation, using `Ref`s | an **adapter** |

The service depends on the **port** only. A SQLite adapter (like `uas/src/repository/sqlite/`) or a test stub (`test/todo/ServiceSpec`) can replace the in-memory one without touching the service.

### Syntax used here

| Code | Meaning |
|---|---|
| `UIO[Option[Todo]]` | "finding" can't fail; a missing todo is `None`, not an error. The **service** decides whether missing is an error. |
| `lastId.updateAndGet(_ + 1).map(TodoId(_))` | increment the counter, wrap the result as an id |
| `store.update(_.updated(todo.id, todo))` | insert or replace in the Map (folder 03) inside the Ref |
| `ZLayer.fromZIO:` followed by a `for … yield` | the layer runs an effect (making two Refs) to build the repository (folder 10) |

---

## 3. Service: the use cases (`service/`)

| File | Contains |
|---|---|
| `TodoService.scala` | the trait: what the app can **do** (`create`, `find`, `complete`, `list`) |
| `TodoServiceLive.scala` | the implementation + its layer |

**Naming convention**: `XxxService` is the trait and `XxxServiceLive` is the real implementation. Tests can provide a different one.

Each method follows the same shape: **validate → load → apply the rule → save**.

```scala
def complete(id: TodoId): IO[TodoError, Todo] =
  for
    todo <- find(id)                           // load (may fail: NotFound)
    done <- ZIO.fromEither(todo.complete)      // rule from the entity (may fail: AlreadyDone)
    _    <- repo.save(done)                    // save
  yield done
```

| New syntax | Meaning |
|---|---|
| `ZIO.fromEither(Title.from(rawTitle))` | lift the domain's `Either` into a ZIO effect: `Left` becomes a typed failure |
| `repo.find(id).someOrFail(TodoError.NotFound(id))` | `UIO[Option[Todo]]` becomes `IO[TodoError, Todo]`: a `None` turns into the given error |
| `todo = Todo(id, title, ...)` inside `for` | a plain value binding: no effect is run (folder 09) |
| `IO[TodoError, Todo]` in every signature | the type documents exactly what can go wrong |

---

## 4. CLI presentation (`cli/`)

| File | Contains |
|---|---|
| `Format.scala` | **top-level functions** `message(error)` and `show(todo)`: how errors and todos look as text |
| `Main.scala` | `attempt`, `program`, and the `Main` object with the wiring |

| Syntax | Meaning |
|---|---|
| `error match case TodoError.InvalidTitle(reason) => ...` | an **exhaustive** match: adding a new `TodoError` case won't compile until it is handled here |
| `.fold(error => ..., todo => ...)` | turn both outcomes into a String, so the effect **cannot fail** any more (`UIO`) |
| `Console.printLine(...).orDie` | printing can technically fail (`IOException`); treat that as a defect (folder 09) |
| `ZIO.foreachDiscard(todos)(...)` | run an effect per element, ignoring the results |
| `f"$label%-24s $line"` | pad the label to 24 characters for aligned output |
| `program: URIO[TodoService, Unit]` | the program needs a `TodoService` (the trait), and doesn't care how it's built |
| `def run = program.provide(TodoServiceLive.layer, InMemoryTodoRepository.layer)` | the **composition root**: the only place that names concrete classes |

---

## 5. HTTP presentation (`http/`): zio-http and zio-schema

### DTOs and JSON (`Dtos.scala`)

A **DTO** (data transfer object) is the shape of the JSON on the wire. It is **separate** from the domain model:

```scala
final case class TodoDto(id: Int, title: String, done: Boolean)

object TodoDto:
  given Schema[TodoDto] = DeriveSchema.gen[TodoDto]
  def from(todo: Todo): TodoDto = ...
```

- **`Schema[A]`** (zio-schema) is a type class (folder 07) that describes the structure of `A`. `DeriveSchema.gen[A]` generates it from the case class fields at compile time.
- With a `Schema`, zio-http can **encode** (`Body.from(value)`) and **decode** (`request.body.to[A]`) JSON. Both also need `import zio.schema.codec.JsonCodec.schemaBasedBinaryCodec`, the given that turns a Schema into a JSON codec.
- **Why not send `Todo` directly?** `Todo` uses `TodoId`, `Title` and `TodoStatus`. The DTO uses plain `Int`, `String` and `Boolean`, so the API contract stays stable even if the domain is refactored. `TodoDto.from(todo)` is the one place that knows both shapes.

### Responses and error mapping (`Responses.scala`)

| Code | Meaning |
|---|---|
| `def json[A: Schema](value: A, status: Status = Status.Ok): Response` | "any A that has a Schema" (a context bound) becomes a JSON response |
| `Response(status = ..., body = Body.from(value))` | build a response by hand |
| `.addHeader(Header.ContentType(MediaType.application.json))` | set `Content-Type: application/json` |
| `fromTodoError(error)` | `InvalidTitle` → **400**, `NotFound` → **404**, `AlreadyDone` → **409** |

This is the HTTP twin of `todo.cli.message`: the same domain errors, a different presentation.

### Routes (`TodoRoutes.scala`)

```scala
val routes: Routes[TodoService, Response] = Routes(
  Method.GET / "todos" / int("id") -> handler { (id: Int, _: Request) => ... },
  ...
)
```

| Syntax | Meaning |
|---|---|
| `Routes[Env, Err]` | a set of endpoints; `Env` = services the handlers need, `Err` = their error type. `Response` as the error type means every error has already been turned into a response |
| `Method.GET / Root` | the path `/` |
| `Method.GET / "todos"` | the path `/todos` |
| `Method.GET / "todos" / int("id")` | `/todos/<number>`; `int("id")` parses the segment and **passes it to the handler** |
| `pattern -> handler(...)` | connects a path pattern to the code that answers it |
| `handler(Response.text("..."))` | a constant response |
| `handler { (request: Request) => ... }` | a handler that reads the request |
| `handler { (id: Int, request: Request) => ... }` | path parameters come first, then the request |
| `request.queryParam("done")` | `Option[String]` for `?done=...` |
| `request.body.to[CreateTodoDto]` | decode the JSON body (needs a `Schema`); fails on invalid JSON |
| `.orElseFail(Responses.badBody)` | replace any decoding error with our 400 response |
| `.mapError(Responses.fromTodoError)` | domain error → HTTP response (the error channel) |
| `.mapBoth(onError, onSuccess)` | `mapError` and `map` in one call |
| `ZIO.serviceWithZIO[TodoService](_.create(...))` | call the service from the environment (folder 10) |

Notice what the handlers **don't** do: validate titles, check whether a todo is done, or touch storage. They only translate HTTP into service calls and back.

### Server and middleware (`Main.scala`)

```scala
val app = TodoRoutes.routes @@ Middleware.requestLogging() @@ Middleware.addHeader("X-Powered-By", "ZIO")

Server.serve(app).provide(Server.defaultWithPort(8081), TodoServiceLive.layer, InMemoryTodoRepository.layer)
```

| Syntax | Meaning |
|---|---|
| `routes @@ middleware` | wrap every route with extra behaviour (logging, headers, auth in `uas`) |
| `Middleware.requestLogging()` | log each request: method, path, status, duration |
| `Server.serve(routes)` | an effect that serves forever; it needs a `Server` and whatever the routes need |
| `Server.defaultWithPort(8081)` | the `Server` layer |
| `.provide(...)` | the **same** service and repository layers as the CLI, plus the server |

---

## 6. Testing each layer (`test/todo/`)

| Spec | Layer | How |
|---|---|---|
| `DomainSpec` | domain | plain function calls: no ZIO runtime, nothing to provide |
| `ServiceSpec` | service | the real `TodoServiceLive` with the in-memory repository, **or** with `AlwaysDoneRepository`, a hand-written stub |
| `HttpSpec` | HTTP | `TodoRoutes.routes.runZIO(request)` runs a request **in-process**: no port, no network |

`suite(...).provide(...)` gives each test a fresh set of layers, so tests don't share state.

---

## Takeaways

1. **Domain**: opaque value objects, smart constructors, rules as entity methods, an error enum. No dependencies.
2. **Repository**: a trait (port) plus implementations (adapters).
3. **Service**: validate → load → rule → save, with typed errors in every signature.
4. **Presentation** (CLI or HTTP) only translates: input → service call → output, and domain error → message or status code.
5. **DTOs** keep the API's JSON shape separate from the domain model.
