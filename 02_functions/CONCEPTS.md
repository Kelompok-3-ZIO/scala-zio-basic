# 02 functions: concepts

In functional programming, **functions are values**: you can store them, pass them to other functions, and return them. This folder shows the two ways to write a function (methods and lambdas), and the techniques built on them.

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Methods.scala` | `functions.methods.run` | `def`, default and named arguments, varargs `Int*`, generic `[A]`, local methods |
| `02_Lambdas.scala` | `functions.lambdas.run` | function values `Int => Int`, `_` placeholders, fewer-braces lambdas, polymorphic functions |
| `03_HigherOrder.scala` | `functions.higherorder.run` | functions as parameters and results, closures, `andThen` / `compose` |
| `04_Currying.scala` | `functions.currying.run` | several parameter lists, partial application, `.curried` |
| `05_ByName.scala` | `functions.byname.run` | by-name parameters `=> A`, writing your own control structures |
| `06_Recursion.scala` | `functions.recursion.run` | recursion, `@tailrec`, accumulators, recursion over lists |
| `07_PartialFunctions.scala` | `functions.partial.run` | `PartialFunction`, `collect`, `lift` |

---

## Methods vs function values

|  | Method (`def`) | Function value (lambda) |
|---|---|---|
| Written as | `def square(n: Int): Int = n * n` | `val square: Int => Int = n => n * n` |
| What it is | a member of a package, object or class | an **object** that can be stored in a variable |
| Can be generic | yes: `def twice[A](x: A)` | yes in Scala 3: `[A] => (a: A) => a` |
| Default / named args | yes | no |
| Passed to `map` etc. | yes: converted automatically | yes |

In everyday code you write **methods** and pass them around freely. The compiler converts a method to a function value when needed ("eta-expansion"): `List("hi").map(shout)` just works.

---

## 1. Methods (01_Methods)

```scala
def add(a: Int, b: Int): Int = a + b
```

- Parameters need types, and the return type can usually be inferred. Writing it is clearer for public methods.
- The body after `=` is an expression. There is no `return`: the last expression is the result.

| Feature | Definition | Call |
|---|---|---|
| default values | `def greet(name: String, greeting: String = "Hello")` | `greet("Ani")` |
| named arguments | (any method) | `greet(greeting = "Hi", name = "Cici")` |
| varargs | `def sumAll(numbers: Int*)` | `sumAll(1, 2, 3)`, or spread a list: `sumAll(list*)` |
| generic | `def twice[A](value: A): (A, A)` | `twice(1)`: `A` is inferred as `Int` |
| local methods | a `def` inside another `def` | only visible inside it |

Inside the method, `numbers: Int*` is a `Seq[Int]`. `list*` at the call site does the opposite: it spreads a collection into separate arguments.

---

## 2. Lambdas (02_Lambdas)

| Syntax | Meaning |
|---|---|
| `Int => Int` | the **type** "function from Int to Int" |
| `(Int, Int) => Int` | a function taking two Ints |
| `n => n * n` | a lambda with one parameter |
| `(a, b) => a * b` | a lambda with two parameters |
| `_ + _` | placeholder syntax: each `_` is the **next** parameter, so this means `(a, b) => a + b` |
| `[A] => (a: A) => a` | a polymorphic function value (Scala 3) |

**Fewer braces** (Scala 3): when the last argument is a lambda, write `:` and put the body on indented lines:

```scala
List(1, 2, 3).map: n =>
  val doubled = n * 2
  doubled + 1
```

It means exactly the same as `.map { n => ... }`.

**Tuple unpacking**: a lambda for a list of pairs can take two parameters directly: `pairs.map((letter, number) => ...)`.

---

## 3. Higher-order functions (03_HigherOrder)

A **higher-order function** takes a function as a parameter, returns one, or both.

```scala
def applyTwice(f: Int => Int, x: Int): Int = f(f(x)) // takes a function
def multiplier(factor: Int): Int => Int = n => n * factor // returns a function
```

`multiplier(3)` returns a lambda that **remembers** `factor = 3` even after `multiplier` has finished. A function that captures variables from where it was created is called a **closure**.

**Composition** builds a new function from two existing ones:

| Expression | Order | `increment` + `square`, applied to 2 |
|---|---|---|
| `f.andThen(g)` | `f` first, then `g` | `(2 + 1)² = 9` |
| `f.compose(g)` | `g` first, then `f` | `2² + 1 = 5` |

`map`, `filter` and `foldLeft` (folder 03) are all higher-order functions. So is almost every ZIO operator.

---

## 4. Currying and partial application (04_Currying)

```scala
def addCurried(a: Int)(b: Int): Int = a + b   // two parameter lists
val add10: Int => Int = addCurried(10)        // supply the first list only
add10(5)                                      // 15
```

| Technique | Example | Result |
|---|---|---|
| currying: several parameter lists | `addCurried(10)` | a function waiting for `b` |
| partial application with `_` | `add(5, _)` | `Int => Int` |
| converting a function | `multiply.curried` | `Int => Int => Int` |

You will see multiple parameter lists a lot in Scala libraries, for three reasons:
- it allows the `xs.foldLeft(0)(_ + _)` shape, where the start value comes first and the lambda second
- it allows the block style for the last list: `repeat(2):` with an indented body
- the last list can be `(using ...)` for givens (folder 07)

---

## 5. By-name parameters (05_ByName)

| Parameter | When is the argument evaluated? |
|---|---|
| `x: Int` (by value, the default) | once, **before** the call |
| `x: => Int` (by name) | **every time** `x` is used inside, possibly never |

```scala
def repeat(times: Int)(body: => Unit): Unit =
  for _ <- 1 to times do body   // body runs `times` times

repeat(2):
  println("hello")              // looks like a built-in loop
```

By-name parameters let you write your own control structures, and lazy fallbacks like `getOrElse(default)`. `noisyZero` in the file prints when it runs, so you can see that the fallback was never evaluated when the value was present.

ZIO uses this everywhere: `ZIO.succeed(println("hi"))` does **not** print immediately, because its argument is by-name. That is how ZIO builds a description of a program instead of running it (folder 09).

---

## 6. Recursion (06_Recursion)

```scala
def factorial(n: Int): BigInt =
  if n <= 1 then 1 else n * factorial(n - 1)
```

Each call waits for the next one to finish, so a very large `n` overflows the stack.

**Tail recursion**: if the recursive call is the **very last** thing the function does, the compiler turns it into a loop. You usually carry the partial result along in an **accumulator** parameter:

```scala
def factorialTail(n: Int): BigInt =
  @tailrec
  def loop(i: Int, accumulator: BigInt): BigInt =
    if i <= 1 then accumulator else loop(i - 1, accumulator * i)
  loop(n, 1)
```

`@tailrec` asks the compiler to **check** that the call really is in tail position; if it isn't, you get a compile error.

**Recursion over a list** follows its two shapes:

```scala
def sum(list: List[Int]): Int = list match
  case Nil          => 0                  // empty
  case head :: tail => head + sum(tail)   // first element :: the rest
```

---

## 7. Partial functions (07_PartialFunctions)

A `PartialFunction[A, B]` is defined only for **some** inputs. You write it as a block of `case`s:

```scala
val half: PartialFunction[Int, Int] =
  case n if n % 2 == 0 => n / 2
```

| Use | Result |
|---|---|
| `half.isDefinedAt(3)` | `false` |
| `half(4)` | `2` (calling it on 3 would throw a `MatchError`) |
| `List(1, 2, 3, 4).collect(half)` | `List(1, 2)`: filter and map in one step |
| `half.lift` | `Int => Option[Int]`: a safe total function |

You already use partial functions without noticing: `{ case ... => ... }` passed to `collect`, `catchSome` (ZIO), or `try … catch`.

---

## Takeaways

1. Write `def`s; pass them around as values freely.
2. Small lambdas: `_ + 1`. Longer ones: the fewer-braces style `.map: x =>`.
3. Several parameter lists and by-name parameters are what make library calls like `foldLeft(0)(...)`, `repeat(2): ...` and `ZIO.succeed(...)` look the way they do.
4. Recursion replaces loops. Use `@tailrec` with an accumulator when the input can be large.
