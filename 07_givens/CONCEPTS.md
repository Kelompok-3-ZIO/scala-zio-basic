# 07 givens: concepts

**Contextual abstractions** are features where the compiler fills in something for you: a method on a type you don't own (`extension`), or an argument you didn't pass (`given` / `using`). They are how libraries feel "magic". For example, zio-http turns your case class into JSON because a `given Schema[TodoDto]` exists.

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Extensions.scala` | `givens.extensions.run` | `extension` methods, generic extensions |
| `02_TypeClasses.scala` | `givens.typeclasses.run` | the type class pattern: `trait`, `given`, `using`, context bounds, `summon`, `import X.given` |
| `03_Monoid.scala` | `givens.monoid.run` | a classic type class; givens that depend on other givens |
| `04_ImportingGivens.scala` | `givens.importing.run` | named givens, importing them, passing one explicitly with `using` |
| `05_DerivesAndConversions.scala` | `givens.derivation.run` | `derives`, `Conversion` |
| `06_ContextFunctions.scala` | `givens.contextfunctions.run` | context function types `A ?=> B` |

---

## 1. Extension methods (01_Extensions)

```scala
extension (n: Int)
  def isEven: Boolean = n % 2 == 0
  def squared: Int    = n * n

extension [A](list: List[A])         // generic
  def second: Option[A] = list.drop(1).headOption
```

After these definitions, `4.isEven` and `List(1, 2, 3).second` compile. Nothing is changed in `Int` or `List`. The compiler rewrites `4.isEven` to a call of your function.

Extensions must be **in scope**: defined in the same package or file, imported, or inside a type class instance (next section). They are also how opaque types get methods (`todo.id.value`, `title.text`).

---

## 2. Type classes (02_TypeClasses)

A **type class** describes a capability ("can be shown", "can be combined", "can be serialised to JSON") separately from the types that have it. It has three parts:

| Part | Code | Role |
|---|---|---|
| 1. the type class | `trait Show[A]: def show(a: A): String` | **what** the capability is |
| 2. instances | `given Show[Int] with def show(a: Int) = ...` | **how** each type does it |
| 3. a method that needs it | `def describe[A](a: A)(using s: Show[A])` | the compiler **finds** the instance |

Why not just `class User extends Showable`?
- You can't add `extends` to `Int`, `String` or `List`; a type class can still give them the capability.
- Instances can be **derived** from others: "a list is showable if its elements are".

### Writing instances

| Form | Example |
|---|---|
| with a body | `given Show[Int] with` followed by `def show(a: Int): String = s"Int($a)"` |
| from a lambda (single-method trait) | `given Show[User] = (user: User) => s"User ${user.name}"` |
| conditional: depends on another given | `given [A](using inner: Show[A]): Show[List[A]] with ...` |
| named | `given byAge: Ordering[User] = ...` (see file 04) |

### Asking for an instance

| Syntax | Meaning |
|---|---|
| `(using s: Show[A])` | "the caller doesn't pass this; find a given `Show[A]`" |
| `[A: Show]` | **context bound**, short for `(using Show[A])` without a name |
| `summon[Show[A]]` | fetch the instance when it has no name |
| `Show[Int]` | calls the companion's `apply`, which itself uses `using`: a nicer `summon` |

### Where does the compiler look?

1. local givens and imported givens in the current scope
2. the **companion objects** of the types involved (`object Show`, `object User`)

Instances in a companion are found **without any import**. That is why `describe(User("Ani", 20))` works: `given Show[User]` lives in `object User`.

If none is found, you get a **compile error**: `describe(3.14)` fails because there is no `Show[Double]`. You find out before the code runs.

`import Show.given` imports all givens from `Show`. A normal `import Show.*` does **not** include givens; they must be imported explicitly.

An `extension` defined **inside** the type class (`extension (a: A) def pretty`) becomes available on any value whose type has an instance in scope: `42.pretty`.

---

## 3. Monoid (03_Monoid)

```scala
trait Monoid[A]:
  def empty: A
  def combine(x: A, y: A): A
```

"An empty value plus a way to combine two values" describes:
- `Int` addition (0, `+`)
- `String` concatenation (`""`, `+`)
- merging Maps

With it, one generic function folds any list: `combineAll(items)` uses `foldLeft(monoid.empty)(monoid.combine)`.

The Map instance shows a **conditional given**: `Monoid[Map[K, V]]` exists whenever a `Monoid[V]` exists. Combining `Map("a" -> 1)` and `Map("a" -> 2)` uses `Monoid[Int]` for the clashing values, giving `Map(a -> 3)`.

---

## 4. Importing and passing givens (04_ImportingGivens)

- A given defined in a **normal object** (not a companion of the types involved) is not found automatically. You must `import CustomOrderings.given` (all of them) or `import CustomOrderings.byAge` (one, by name).
- You can always **pass an instance explicitly**: `users.sorted(using byName)`. This is handy to override the default for one call.

`Ordering` is the standard library's type class for sorting. `sorted`, `max` and `sortBy` all take a `(using Ordering[A])`. `Ordering.by(user => (user.age, user.name))` builds one from a key; tuples compare element by element.

---

## 5. `derives` and `Conversion` (05_DerivesAndConversions)

**`derives`** asks the compiler to generate an instance from the shape of a case class or enum:

```scala
case class Point(x: Int, y: Int) derives CanEqual
```

Libraries plug into the same mechanism: `derives Schema` (zio-schema), `derives JsonCodec`, ... The ZIO folders use the explicit form instead: `given Schema[TodoDto] = DeriveSchema.gen[TodoDto]`.

**`Conversion[A, B]`** lets an `A` be used where a `B` is expected:

```scala
given Conversion[Double, Meters] = Meters(_)
walk(5.0)   // the Double becomes Meters(5.0)
```

It needs `import scala.language.implicitConversions` at the call site. Use it **sparingly**: hidden conversions make code hard to follow.

---

## 6. Context functions (06_ContextFunctions)

```scala
def logLine(message: String): RequestId ?=> String =
  s"[${summon[RequestId].value}] $message"
```

`RequestId ?=> String` is "a String, computed with a `RequestId` that will be supplied as a given". Wherever `logLine` is called, a `given RequestId` must be in scope, and it is passed automatically.

`given RequestId = RequestId("req-42")` inside a method is a **local given**: it is visible only in that block. This is the pattern for passing context such as a request id or a transaction without threading it through every call by hand.

---

## How this connects to ZIO

| You will see | It is |
|---|---|
| `given Schema[TodoDto] = DeriveSchema.gen[TodoDto]` | a type class instance; zio-http uses it to read and write JSON |
| `def json[A: Schema](value: A)` | a context bound: "any A that has a Schema" |
| `import zio.schema.codec.JsonCodec.schemaBasedBinaryCodec` | importing a given that turns any `Schema` into a JSON codec, which `Body.from` and `body.to[A]` use |
| `extension (id: TodoId) def value` | methods on an opaque type |

---

## Takeaways

1. `extension` adds methods to types you don't own.
2. Type class = `trait` (capability) + `given` instances + `using` / context bound (requirement).
3. Put instances in the companion object so they are found without imports.
4. A missing instance is a **compile** error. That is a feature: you find out before running.
