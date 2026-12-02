# 03 collections: concepts

Scala's collections are **immutable by default**. Every "change" (adding, removing, sorting) returns a **new** collection and leaves the old one untouched. Instead of loops that modify things, you chain transformations: `list.filter(...).map(...).sum`.

| File | Run with `-M` | New ideas |
|---|---|---|
| `01_Kinds.scala` | `collections.kinds.run` | List, Vector, Set, Map, Range, Array; `fill` / `tabulate` |
| `02_Lists.scala` | `collections.lists.run` | `::` / `+:` / `:+` / `++`, `head` / `tail`, matching on `head :: tail` |
| `03_MapFilterFold.scala` | `collections.mapfilterfold.run` | `map`, `filter`, `flatMap`, `collect`, `foldLeft`, `reduce`, `scanLeft` |
| `04_SearchSortGroup.scala` | `collections.searchsortgroup.run` | `find` / `exists`, `sortBy`, `take` / `drop`, `groupBy`, `partition`, `zip`, `mkString` |
| `05_SetsAndMaps.scala` | `collections.setsandmaps.run` | set algebra, Map lookup (`get` vs `apply`), Map updates and transforms |
| `06_ForComprehensions.scala` | `collections.forcomprehensions.run` | what `for … yield` really is |
| `07_LazyCollections.scala` | `collections.lazycollections.run` | `LazyList`, `Iterator`, `.view` |
| `08_Mutable.scala` | `collections.mutable.run` | `ListBuffer`, `ArrayBuffer`, mutable `Map`, `Array`; renaming an import |

---

## 1. Which collection? (01_Kinds)

| Type | Shape | Good at | Write it as |
|---|---|---|---|
| `List[A]` | linked list | working at the front, recursion, pattern matching | `List(1, 2, 3)`, `Nil` |
| `Vector[A]` | tree of arrays | fast index access and appends anywhere | `Vector(1, 2, 3)` |
| `Set[A]` | unique values | "does it contain x?" | `Set(1, 2, 3)` |
| `Map[K, V]` | key -> value | lookup by key | `Map("a" -> 1)` |
| `Range` | numbers on demand | loops | `1 to 5`, `0 until 3` |
| `Array[A]` | Java array | Java interop, raw speed (**mutable!**) | `Array(1, 2, 3)` |

`List` is the usual choice in functional code; switch to `Vector` when you need `xs(i)` on large data.

Ways to build a collection:
- `List.empty[Int]` or `Nil`: an empty list
- `List.fill(3)("x")`: three copies of `"x"`
- `List.tabulate(4)(i => i * i)`: built from each index

---

## 2. Lists (02_Lists)

| Operator | Meaning | Cost |
|---|---|---|
| `1 :: xs` | prepend | cheap |
| `0 +: xs` | prepend (works on every sequence) | cheap for List |
| `xs :+ 4` | append | slow for long Lists |
| `xs ++ ys` | concatenate | |

> A trick to remember which side is which: the **colon** is on the **collection's** side. `+:` prepends, `:+` appends.

Reading parts of a list:
- `head` and `last` **throw** on an empty list. Use `headOption` / `lastOption` instead.
- `tail` is everything except the first element.
- `xs(1)` reads by index.

A list is always one of two shapes, which pattern matching uses directly:

```scala
list match
  case Nil                  => "empty"
  case only :: Nil          => s"one element: $only"
  case first :: second :: _ => s"starts with $first, $second"
```

---

## 3. The core transformations (03_MapFilterFold)

| Method | Does | `List(1, 2, 3)` example |
|---|---|---|
| `map(f)` | transform every element | `.map(_ * 10)` gives `List(10, 20, 30)` |
| `filter(p)` / `filterNot(p)` | keep elements where `p` is true / false | `.filter(_ > 1)` gives `List(2, 3)` |
| `flatMap(f)` | map, where `f` returns a collection, then flatten | `.flatMap(n => List(n, n))` gives `List(1, 1, 2, 2, 3, 3)` |
| `flatten` | list of lists into one list | |
| `collect { case ... }` | filter and map in one step (a partial function, folder 02) | |
| `sum`, `product`, `max`, `min` | aggregates | |

### fold, reduce, scan

```scala
nums.foldLeft(0)(_ + _)  // start at 0, then acc = acc + element, left to right
```

| Method | Start value | Empty collection | Result |
|---|---|---|---|
| `foldLeft(start)(f)` | yes, you choose it | returns `start` | the final value; **can be a different type** than the elements |
| `reduce(f)` | the first element | **throws** | the final value |
| `scanLeft(start)(f)` | yes | `List(start)` | **every** intermediate value |

`foldLeft` is the general tool: `sum`, `max`, `mkString` and even `map` can all be written with it. Folder 07 uses it to combine Maps.

---

## 4. Search, sort, slice, group, zip (04_SearchSortGroup)

| Group | Methods |
|---|---|
| search | `find(p)` returns an `Option`; `exists(p)`, `forall(p)`, `contains(x)` return Booleans; `count(p)` |
| sort | `sorted` (natural order), `sortBy(_.length)` (by a key), `sortWith(_ > _)` (by a comparison), `maxBy` / `minBy` |
| slice | `take(n)`, `drop(n)`, `takeWhile(p)`, `slice(from, until)`, `reverse`, `distinct` |
| group | `groupBy(key)` returns a `Map[Key, List[A]]`; `partition(p)` returns a `(matching, rest)` pair; `grouped(n)` returns chunks |
| zip | `zip(other)` pairs elements up; `zipWithIndex` adds positions; `unzip` splits pairs back |
| text | `mkString(sep)` or `mkString(start, sep, end)` |

`val (small, big) = nums.partition(_ < 5)` combines `partition` with tuple destructuring (folder 01).

---

## 5. Sets and Maps (05_SetsAndMaps)

**Set**:
- `+` adds an element and `-` removes one.
- `union`, `intersect` and `diff` work like set algebra.
- `set(x)` means "contains x?"

**Map lookup**:

| Expression | Missing key |
|---|---|
| `ages("ani")` | **throws** an exception |
| `ages.get("zed")` | `None` (it returns an `Option`) |
| `ages.getOrElse("zed", 0)` | `0` |

**Map "changes"** (each returns a new Map):
- `ages + ("cici" -> 19)` adds or replaces a key
- `ages.updated("ani", 21)` sets one key's value
- `ages - "budi"` removes a key

**Map transformations**: elements are `(key, value)` pairs, so lambdas can take two parameters:

```scala
ages.map((name, age) => name.toUpperCase -> (age + 1))
ages.filter((_, age) => age > 21)
ages.view.mapValues(_ * 2).toMap       // change values only
for (name, age) <- ages do println(...)
```

---

## 6. for-comprehensions (06_ForComprehensions)

`for … yield` is **syntactic sugar**. The compiler rewrites it into method calls:

| You write | The compiler produces |
|---|---|
| `for x <- xs yield f(x)` | `xs.map(x => f(x))` |
| `for x <- xs; y <- ys yield (x, y)` | `xs.flatMap(x => ys.map(y => (x, y)))` |
| `for x <- xs if p(x) yield x` | `xs.withFilter(p).map(x => x)` |

So a for-comprehension works on **any** type with `map` / `flatMap`, not only collections:

| Type | `<-` means | It stops early when |
|---|---|---|
| `List` | "for each element" | never; it combines everything |
| `Option` | "if there is a value" | a `None` appears |
| `Either` (folder 05) | "if it is a Right" | a `Left` appears |
| `ZIO` (folder 09) | "run this effect, take its result" | the effect fails |

This one idea is how ZIO programs are written later.

---

## 7. Lazy collections (07_LazyCollections)

| Type | Behaviour |
|---|---|
| `LazyList` | elements are computed when first needed, then remembered, so it can be **infinite** (`LazyList.from(1)`) |
| `Iterator` | computed on demand, **one pass only** |
| `.view` | a lazy wrapper around any collection; the steps run element by element, with no intermediate lists |

`#::` builds a LazyList lazily: `0 #:: 1 #:: rest`. The Fibonacci example is a `lazy val` because it refers to itself.

---

## 8. Mutable collections (08_Mutable)

Sometimes a local mutable buffer is simpler or faster. Mutable collections live in `scala.collection.mutable`:

| Type | Change it with |
|---|---|
| `ListBuffer` | `+=` (add one), `++=` (add many), `-=` (remove) |
| `ArrayBuffer` | `append`, `buf(i) = x` |
| `mutable.Map` | `m(key) = value`, `m.update(key, value)` |
| `Array` | `array(i) = x` |

Convert back with `.toList` / `.toMap` before sharing the result. Keep mutation **local**: never expose a mutable collection from a function.

**New import syntax** in this file: `import scala.collection.mutable.Map as MutableMap` renames an import, so it does not clash with the immutable `Map`.

---

## Takeaways

1. Collections are immutable: chain `filter` / `map` / `fold` instead of looping and modifying.
2. Prefer the safe versions: `headOption`, `get`, `find` return `Option`s instead of throwing.
3. `foldLeft` is the general-purpose loop.
4. `for … yield` is just `flatMap` + `map`, which is why it also works for `Option`, `Either` and ZIO.
