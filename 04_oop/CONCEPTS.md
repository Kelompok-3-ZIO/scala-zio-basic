# 04 oop: concepts

Scala is both object-oriented and functional. This folder covers the OO side: classes, objects, traits and case classes. In this repo's architecture they have clear jobs:
- **traits** describe services (`TodoRepository`)
- **classes** implement them (`InMemoryTodoRepository`)
- **case classes** hold data (`Todo`)
- **objects** hold layers and factories (`InMemoryTodoRepository.layer`)

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Classes.scala` | `oop.classes.run` | constructor parameters, `require`, auxiliary constructors, `override`, `end` markers, setters |
| `02_Objects.scala` | `oop.objects.run` | singleton `object`, companion objects, private constructors, `apply` factories |
| `03_Traits.scala` | `oop.traits.run` | abstract and concrete members, mixing in several traits, trait parameters, anonymous classes |
| `04_Inheritance.scala` | `oop.inheritance.run` | abstract classes, `extends`, `override`, `super`, `protected`, `final` |
| `05_TraitComposition.scala` | `oop.traitcomposition.run` | stackable traits (linearization), self types |
| `06_CaseClasses.scala` | `oop.caseclasses.run` | case classes, value equality, `copy`, destructuring, tuple conversions |

---

## Which one should I use?

| You need | Use | Example in this repo |
|---|---|---|
| immutable data | `case class` | `Todo`, `TodoDto` |
| a fixed set of alternatives | `enum` (folder 05) | `TodoStatus`, `TodoError` |
| a contract / interface | `trait` | `TodoService`, `TodoRepository` |
| an implementation with dependencies | `class` (often `final class`) | `TodoServiceLive(repo)` |
| exactly one instance, or "static" members | `object` | `TodoRoutes`, `InMemoryTodoRepository.layer` |

---

## 1. Classes (01_Classes)

```scala
class Account(val owner: String, private var balance: Double, currency: String):
  require(balance >= 0, "balance must be >= 0")
  def this(owner: String) = this(owner, 0.0, "IDR")
  def deposit(amount: Double): Account =
    balance += amount
    this
  def current: Double = balance
  override def toString: String = s"Account($owner, $balance $currency)"
end Account
```

**Constructor parameters** go right after the class name:

| Written as | Becomes |
|---|---|
| `val owner` | a public, read-only field |
| `var x` | a public, mutable field |
| `private var balance` | a mutable field only the class can see |
| `currency` (no keyword) | a plain parameter: usable inside the class, invisible outside |

- **The class body is the constructor.** Statements like `require(...)` run when the object is created. `require` throws `IllegalArgumentException` if the condition is false.
- `def this(...)` is an **auxiliary constructor**, and must call another constructor first.
- A method with **no parentheses** (`def current: Double`) reads like a field: `account.current`.
- `override` is **required** when replacing a member that already has an implementation, here `toString` from `Any`.
- `end Account` is an optional **end marker** (Scala 3), useful when a class is long.
- **No `new` needed** in Scala 3: `Account("Ani", 100, "IDR")`.

**Setters**: a method named `target_=` lets callers write `thermostat.target = 99`. The method still runs, so it can validate or clamp the value.

---

## 2. Objects (02_Objects)

`object IdGenerator:` defines a **singleton**: exactly one instance, created on first use. Scala has no `static`; members you would make static in Java go in an `object`.

**Companion object**: a `class` and an `object` with the same name, in the same file. They can see each other's private members. Typical uses:

```scala
class Temperature private (val celsius: Double): // `private` before the parameters = private constructor
  ...

object Temperature:
  def apply(celsius: Double): Temperature = new Temperature(celsius)
  def fromFahrenheit(f: Double): Temperature = ...
  val Freezing: Temperature = Temperature(0)
```

- `Temperature(30)` is sugar for `Temperature.apply(30)`. An `apply` method lets an object be called like a function.
- With a **private constructor**, the companion's factory methods are the only way to create instances, so the companion can validate input or pick a representation. `new` is needed inside the companion only because the constructor is private.
- This "only the companion can create it" idea becomes the **smart constructor** `Title.from` in `11_architecture`.
- In ZIO code, companions are where the `layer` of each service lives.

---

## 3. Traits (03_Traits)

A trait is an interface that may also contain implemented methods:

```scala
trait Greeter:
  def name: String                          // abstract: no body, subclasses must provide it
  def greet(): String = s"Hello from $name" // concrete: inherited as-is
```

- `class Service(...) extends Greeter, Logger, Tagged("svc")`: a class may extend **one** class but **many** traits, separated by commas.
- `trait Tagged(val tag: String)`: Scala 3 traits can take **parameters**.
- `x.isInstanceOf[Logger]` checks a type at runtime. You rarely need it; pattern matching is nicer.
- **Anonymous class**: implement a trait on the spot. The `:` starts an indented body:
  ```scala
  val anonymous = new Greeter:
    def name = "an anonymous class"
  ```

---

## 4. Inheritance (04_Inheritance)

| Keyword | Meaning |
|---|---|
| `abstract class Animal(val name: String)` | a class that cannot be instantiated and may have abstract members |
| `class Dog(name: String) extends Animal(name)` | pass constructor arguments to the parent |
| `override def sound = "Yip"` | replace an inherited implementation |
| `super.speak()` | call the parent's version |
| `protected def secret` | visible in subclasses, not outside |
| `final class Puppy` | nobody can extend this class |

**Dynamic dispatch**: `animals.foreach(_.speak())` calls each object's own `sound`.

> trait or abstract class? Prefer traits; they compose. Use an abstract class when you need a constructor that subclasses must call, or Java compatibility.

---

## 5. Composing traits (05_TraitComposition)

**Stackable traits**: several traits override the same method and call `super`:

```scala
class Cleaner extends Pipeline, Trim, Upper
```

`super` follows the **linearization**: the mix-in order read **right to left**. So `Cleaner().process(x)` runs `Upper`, then `Trim`, then `Pipeline`.

**Self type**:

```scala
trait Auditor:
  this: Logger =>
  def audit(event: String): String = log(...)
```

`this: Logger =>` means "anything that extends `Auditor` must **also** be a `Logger`". `Auditor` can call `log` without extending `Logger` itself. This was the old way of declaring dependencies; ZIO layers (folder 10) replace it in modern code.

---

## 6. Case classes (06_CaseClasses)

```scala
case class Point(x: Int, y: Int)
```

Adding `case` gives you, for free:

| Feature | What it means |
|---|---|
| fields are `val`s | `p.x` is public and immutable |
| `equals` / `hashCode` by value | `Point(1, 2) == Point(1, 2)` is `true` |
| a readable `toString` | prints `Point(1,2)` |
| `apply` | `Point(1, 2)` without `new` |
| `copy` | `p.copy(y = 5)`: a changed version, the original stays the same |
| `unapply` | usable in pattern matching: `case Point(x, y) =>` |

**Immutable updates**, including nested ones:

```scala
val moved = ani.copy(address = ani.address.copy(city = "Jakarta"))
```

**Destructuring nested data**:

```scala
ani match
  case Person(name, age, Address(city)) => ...
```

Operators are just methods: `def +(other: Point)` makes `p1 + p2` work (folder 08 covers more).

Tuple conversions:
- `(Point.apply).tupled((5, 6))` turns a tuple into a `Point`.
- `Tuple.fromProductTyped(p1)` turns a `Point` into a tuple.

> Declare case classes `final` (`final case class`), as the ZIO folders do. Extending a case class breaks its equality.

---

## Takeaways

1. Data goes in `case class`es: immutable, compared by value, updated with `copy`.
2. Contracts go in `trait`s; implementations go in classes; factories and layers go in companion `object`s.
3. Private constructors plus companion factories mean invalid objects can't be created.
4. Composition (traits, constructor parameters) is preferred over deep inheritance.
