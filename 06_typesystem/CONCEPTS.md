# 06 typesystem: concepts

Scala's type system lets the compiler catch mistakes that other languages only find at runtime. This folder covers the type features you will actually read in library and ZIO code:
- generics and variance, so `ZIO[-R, +E, +A]` makes sense
- opaque types, used for `TodoId` and `Title`
- union and intersection types: the `UserRepo & Database` in ZIO environments is an intersection
- higher-kinded types

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Generics.scala` | `typesystem.generics.run` | type parameters on classes and methods |
| `02_Variance.scala` | `typesystem.variance.run` | `+A` covariance, `-A` contravariance, invariance |
| `03_Bounds.scala` | `typesystem.bounds.run` | upper bounds `A <: T`, lower bounds `B >: A` |
| `04_OpaqueTypes.scala` | `typesystem.opaquetypes.run` | type aliases vs opaque types, extensions on them |
| `05_UnionAndIntersection.scala` | `typesystem.unions.run` | `A \| B`, `A & B`, literal types |
| `06_HigherKinded.scala` | `typesystem.higherkinded.run` | `F[_]`, type lambdas `[X] =>> ...` |
| `07_MatchTypes.scala` | `typesystem.matchtypes.run` | match types, `Nothing`, the wildcard `?` |

---

## 1. Generics (01_Generics)

```scala
final case class Box[A](value: A):
  def map[B](f: A => B): Box[B] = Box(f(value))

def pairUp[A, B](a: A, b: B): (A, B) = (a, b)
```

- `[A]` is a **type parameter**: a placeholder the user of `Box` fills in (`Box[Int]`, `Box[String]`).
- Usually the compiler infers it: `Box(21)` is a `Box[Int]`.
- You can also write it explicitly: `pairUp[String, Boolean]("x", true)`.
- A method can add its own type parameters: `map[B]` introduces `B` next to the class's `A`. This is why `Box[String].map(_.length)` gives a `Box[Int]`.

---

## 2. Variance (02_Variance)

Suppose `Cat` extends `Animal`. Is a `Box[Cat]` also a `Box[Animal]`? Variance answers this:

| Declaration | Name | Relationship | Safe when the type... | Examples |
|---|---|---|---|---|
| `Producer[+A]` | covariant | `Producer[Cat]` **is a** `Producer[Animal]` | only **gives out** As | `List`, `Option`, `Either`, ZIO's `E` and `A` |
| `Consumer[-A]` | contravariant | `Consumer[Animal]` **is a** `Consumer[Cat]` (reversed!) | only **takes in** As | function parameters, ZIO's `R` |
| `Cell[A]` | invariant | no relationship | both gives and takes (anything mutable) | `Array`, `Ref` |

The reasoning:
- A shelter that produces cats can stand in for a shelter that produces animals.
- A vet who can treat any animal can stand in for a vet who treats cats.

**Why ZIO is `ZIO[-R, +E, +A]`:**
- An effect that needs **less** (`R = Any`) can be used where more is available.
- An effect that fails with a **more specific** error fits where a general error is expected.

This is why a `UIO[Int]` can be passed anywhere a `ZIO[Database, String, Int]` is expected.

---

## 3. Bounds (03_Bounds)

| Syntax | Meaning | Example use |
|---|---|---|
| `A <: Animal` | **upper** bound: A must be Animal or a subtype | lets the method call `.name` on an A, while still returning the precise type (`Cat`, not `Animal`) |
| `B >: A` | **lower** bound: B must be A or a **super**type | lets you add an `Animal` to a `List[Cat]`; the result widens to `List[Animal]` (this is how `List.prepended` is typed) |

---

## 4. Aliases and opaque types (04_OpaqueTypes)

| Declaration | Is it a new type? | Runtime cost | Use for |
|---|---|---|---|
| `type UserId = Int` | **no**: just another name, fully interchangeable with Int | none | shortening long types (`type Result[A] = Either[String, A]`) |
| `opaque type Email = String` | **yes**, outside its defining scope | none: still a String at runtime | **value objects**: ids, emails, validated text |

```scala
object Emails:
  opaque type Email = String           // inside Emails: Email IS a String

  object Email:
    def from(text: String): Option[Email] = Option.when(text.contains("@"))(text)

  extension (email: Email)
    def domain: String = ...
    def value: String  = email          // the controlled way to read the String
```

- **Inside** the scope where it is defined (here `object Emails`), the compiler knows `Email = String`.
- **Outside**, `Email` is a separate type: `val e: Email = "x@y"` does not compile.
- The only way to make an `Email` is the **smart constructor** `Email.from`, which validates. So every `Email` value is valid.
- Opaque types have no methods of their own, so you add them with `extension` (folder 07).
- `Option.when(condition)(value)` gives `Some(value)` if the condition is true, otherwise `None`.

`11_architecture` uses exactly this for `TodoId` and `Title`. There the scope is the **file**: a top-level opaque type is transparent only inside its own file.

---

## 5. Union, intersection and literal types (05_UnionAndIntersection)

| Type | Read as | Example |
|---|---|---|
| `Int \| String \| Boolean` | **one of** these; match to find out which | `show(1)`, `show("a")` |
| `HasName & HasAge` | **both** of these at once | an object extending both traits |
| `"GET" \| "POST"` | only these exact values (literal types) | `call("DELETE")` does not compile |

Intersections appear in every ZIO program: `ZIO[UserService & Database, ...]` means "needs a UserService **and** a Database" (folder 10).

`object Ani extends HasName, HasAge` is a singleton object implementing both traits, a quick way to make one value with that type.

---

## 6. Higher-kinded types and type lambdas (06_HigherKinded)

`List` on its own is not a type you can create values of; `List[Int]` is. `List` is a **type constructor**, and `F[_]` is how you take one as a parameter:

```scala
trait Functor[F[_]]:                          // F is List, Option, Box, ...
  def map[A, B](fa: F[A])(f: A => B): F[B]

def double[F[_]](fa: F[Int])(using functor: Functor[F]): F[Int] = functor.map(fa)(_ * 2)
```

- `given Functor[List] with ...` provides an instance for List. `given` / `using` are explained in folder 07; read them as "register an implementation" / "ask for one".
- `double(List(1, 2, 3))` and `double(Box(5))` both work: one function, many containers.

**Type lambda** (Scala 3): `Either[String, X]` has two type holes, and `F[_]` needs one. `[X] =>> Either[String, X]` fixes the left one and leaves `X` open, just like a lambda fixes some arguments.

You will mostly **read** these in library signatures rather than write them.

---

## 7. Match types and `Nothing` (07_MatchTypes)

A **match type** computes a type from another type, at compile time:

```scala
type Elem[X] = X match
  case String    => Char
  case List[t]   => t
  case Option[t] => t
```

`firstElem("scala")` has type `Char`, and `firstElem(List(7, 8))` has type `Int`. The compiler knows which.

`List[?]` is a **wildcard** type argument: "a List of something, I don't care what".

**`Nothing`** is the bottom type: it is a subtype of everything and has no values.
- An expression that never finishes normally (`throw ...`, `???`) has type `Nothing`, so it fits anywhere: `if ok then 1 else fail("...")` is still an `Int`.
- `List()` has type `List[Nothing]` and `None` is an `Option[Nothing]`. Thanks to covariance, they fit into any `List[A]` / `Option[A]`.
- In ZIO, `UIO[A] = ZIO[Any, Nothing, A]`: the error type is `Nothing`, so **it cannot fail**.

---

## Takeaways

1. Generics + variance explain library signatures: `+` produces, `-` consumes. `ZIO[-R, +E, +A]` follows the same rule.
2. Opaque types + smart constructors make invalid values impossible, at zero runtime cost.
3. `&` means "needs both", which is how ZIO lists the services a program depends on.
4. `Nothing` in an error position means "cannot fail".
