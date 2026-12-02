# 05 patterns: concepts

This folder covers modelling data as **ADTs** (algebraic data types), taking them apart with **pattern matching**, and treating **errors as values** (`Option`, `Either`, `Try`). This is the most important language folder for the architecture part: `TodoError` and `TodoStatus` are enums, and every layer passes errors around as values.

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Enums.scala` | `patterns.enums.run` | `enum`: simple, with parameters, ADT, generic; exhaustive `match` |
| `02_RecursiveEnum.scala` | `patterns.recursiveenum.run` | enums that contain themselves (trees), `import Json.*` |
| `03_SealedTraits.scala` | `patterns.sealedtraits.run` | `sealed trait` ADTs, type patterns `c: Car` |
| `04_PatternForms.scala` | `patterns.forms.run` | every kind of pattern |
| `05_Extractors.scala` | `patterns.extractors.run` | `unapply`, `unapplySeq`, regex patterns |
| `06_OptionAndEither.scala` | `patterns.optioneither.run` | `Either`, `Left` / `Right`, error enums, chaining with `for` |
| `07_TryAndExceptions.scala` | `patterns.tryexceptions.run` | `Try`, `Success` / `Failure`, `try` / `catch` / `finally` |

---

## What is an ADT?

An **algebraic data type** is built from a **fixed** set of cases:

- **sum type** ("one of"): a `Shape` is a `Circle` **or** a `Rectangle` **or** a `Triangle`
- **product type** ("all of"): a `Rectangle` has a `width` **and** a `height` (a case class or tuple)

Because the set of cases is closed, the compiler can check that a `match` handles every case. Add a new case and every incomplete `match` produces a warning. That is what makes refactoring safe.

---

## 1. Enums (01_Enums)

| Form | Example | Use for |
|---|---|---|
| simple | `enum Color: case Red, Green, Blue` | a fixed list of names (`Role`, `TodoStatus`) |
| with parameters | `enum Planet(val mass: Double, ...)` and `case Earth extends Planet(5.97e24, ...)` | constants with data and methods |
| ADT (cases carry data) | `case Circle(radius: Double)`, `case Rectangle(width: Double, height: Double)` | alternatives with **different** data (`TodoError`) |
| generic | `enum Maybe[+A]: case Just(value: A); case Empty` | containers (this is how `Option` is built) |

Helpers on simple enums:

| Helper | Result |
|---|---|
| `Color.values` | all cases |
| `Color.valueOf("Red")` | the case from a String |
| `Color.Blue.ordinal` | position, starting at 0 |
| `Color.fromOrdinal(1)` | the case at that position |

**Exhaustive match**:

```scala
def area(shape: Shape): Double = shape match
  case Shape.Circle(r)         => math.Pi * r * r
  case Shape.Rectangle(w, h)   => w * h
  case Shape.Triangle(a, b, c) => ...
```

Cases are written `Shape.Circle`. After `import Shape.*` you can write just `Circle`.

`f"$shape%-30s"` pads text to 30 characters (the `f` interpolator, folder 01).

---

## 2. Recursive enums (02_RecursiveEnum)

```scala
enum Json:
  case Num(value: Double)
  case Arr(items: List[Json])        // contains more Json
  case Obj(fields: Map[String, Json])
  ...
```

A case can contain the enum itself, which forms a **tree**. The function that processes it is recursive and follows the same shape: `Arr(items) => items.map(render)...`.

`import Json.*` inside `run` brings the cases into scope, so you can write `Obj(...)` instead of `Json.Obj(...)`. Imports can appear anywhere, not only at the top of a file.

---

## 3. Sealed traits (03_SealedTraits)

The older way to build an ADT, still useful:

```scala
sealed trait Vehicle:
  def wheels: Int
final case class Bike(owner: String) extends Vehicle: ...
final case class Car(plate: String) extends Vehicle:
  def honk: String = "beep"   // only Car has this
```

`sealed` means every subtype must be in **this file**, so the compiler knows the full list.

| Prefer `enum` when | Prefer `sealed trait` when |
|---|---|
| the cases are just data | cases need their own methods or fields |
| | cases must extend other traits too |

**Type pattern**: `case car: Car => car.honk`. It matches by type and gives you the value typed as `Car`, so `honk` is available.

---

## 4. Pattern forms (04_PatternForms)

| Pattern | Matches |
|---|---|
| `case 0` | a literal value |
| `case 1 \| 2 \| 3` | any of these |
| `case n: Int` | any Int, bound to `n` (type pattern) |
| `case n: Int if n < 0` | ...with a **guard** |
| `case (a, b)` | a pair (tuple pattern) |
| `case Nil` / `case List(x)` / `case List(first, _*)` | an empty list / exactly one element / first element and any rest |
| `case Circle(_)` | a case class; `_` ignores a field |
| `case c @ Circle(r)` | `@` names the **whole** value (`c`) while also taking it apart (`r`) |
| `case Some(inner)` | nested patterns: patterns inside patterns |
| `case _` | anything |

The parameter type `Any` lets one function accept everything, which is fine for a demo. Real code matches on a specific ADT, so the compiler can check exhaustiveness.

---

## 5. Extractors (05_Extractors)

Case classes can be used in patterns because they have an `unapply` method. You can write your own:

| Kind | Signature | Pattern |
|---|---|---|
| one value | `def unapply(n: Int): Option[Int]` | `case Even(half) =>` |
| match / no match | `def unapply(s: String): Boolean` | `case Blank() =>` |
| any number of values | `def unapplySeq(s: String): Option[Seq[String]]` | `case Words(first, rest*) =>` |

`Some(...)` means "matched, here are the values"; `None` means "try the next case".

**Regex as a pattern**: `""" ... """.r` makes a `Regex`, and each group `( )` becomes a variable:

```scala
val DateRegex = """(\d{4})-(\d{2})-(\d{2})""".r
"2026-12-02" match
  case DateRegex(year, month, day) => ...
```

---

## 6. Errors as values: `Option` and `Either` (06_OptionAndEither)

Throwing an exception hides failure from the type. These types put it **in** the type:

| Type | Success | Failure | Use when |
|---|---|---|---|
| `Option[A]` | `Some(a)` | `None` | it may be missing, and no reason is needed |
| `Either[E, A]` | `Right(a)` | `Left(e)` | it can fail, and the caller needs to know **why** |
| `Try[A]` | `Success(a)` | `Failure(throwable)` | wrapping code that **throws** |

**Either essentials**:
- `.map(f)` changes only the `Right`. Either is "right-biased".
- `.left.map(f)` changes the `Left`.
- `.fold(onLeft, onRight)` turns both sides into one value.
- `option.toRight("not found")` converts an Option into an Either.
- `Either.cond(test, rightValue, leftValue)` builds one from a Boolean.

**An error enum instead of a String**:

```scala
enum SignupError:
  case MissingName
  case BadAge(reason: String)
```

Callers can `match` on each case and handle each one differently. A String can only be printed. This is exactly what `TodoError` is in `11_architecture`.

**Chaining with `for`** stops at the first `Left`:

```scala
def signup(name: String, ageText: String): Either[SignupError, Signup] =
  for
    validName <- Either.cond(name.nonEmpty, name, SignupError.MissingName)
    age       <- parseAge(ageText).left.map(reason => SignupError.BadAge(reason))
  yield Signup(validName, age)
```

Both lines must have the **same `Left` type** (`SignupError`), which is why `parseAge`'s String error is converted with `.left.map`. ZIO's `mapError` (folder 09) is the same idea.

---

## 7. `Try` and exceptions (07_TryAndExceptions)

`Try(a / b)` runs code that might throw and gives `Success(value)` or `Failure(exception)`. Convert it with `getOrElse`, `toOption` or `toEither`.

Classic `try` / `catch` / `finally` exists, and is also an expression:

```scala
val parsed =
  try "12x".toInt
  catch
    case e: NumberFormatException => 0  // the catch block is a list of patterns
  finally println("always runs")         // finally does not affect the value
```

Use exceptions only at the edges, around Java libraries. Inside your own code, return `Option` / `Either`, or a typed ZIO error.

---

## Takeaways

1. Model alternatives with `enum` (or a `sealed trait`), and let exhaustive matching catch missing cases.
2. Patterns can be nested, guarded, typed, and named with `@`. Your own extractors are just `unapply`.
3. Failure belongs in the type: `Option` when there is no reason, `Either` with an error enum when there is one.
4. `for` over `Either` stops at the first error, which is the same mental model as ZIO.
