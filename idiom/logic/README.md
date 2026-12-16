# semantic-idiom-logic

A predicate as a function, and the connectives that join predicates into new
ones. Plain Kotlin, no dependencies.

A predicate has no structure: a connective builds a new function, not a tree,
so it cannot be walked, printed or translated into a query. A rule that has to
be, such as a specification of DDD, keeps a tree of its own and turns it into a
predicate.

## Predicate

`Predicate` is a `fun interface`, so a lambda is one.

```kotlin
val isPositive = Predicate<BigDecimal> { amount -> amount.signum() > 0 }
val isActive = Predicate<Account> { account -> account.isActive() }

isActive.evaluate(account)
```

## Connectives

`and`, `or` and `xor` are infix, `not` is the operator `!`. `and` and `or`
stop as soon as the answer is known.

```kotlin
val canWithdraw = isActive and isVerified
val isOpen = isActive or isPending
val isChanged = wasActive xor isActive
val isBlocked = !isActive
```

`on` evaluates a predicate over a property, as `Predicates.compose` of Guava:

```kotlin
val hasMoney = isPositive.on(Account::balance)
```

`Predicate.allOf`, `Predicate.anyOf` and `Predicate.noneOf` join a list of predicates, given as arguments or
as an `Iterable`; the list is copied, so a later change of it changes nothing.
An empty list gives the neutral value: `true` for `allOf` and `noneOf`, `false`
for `anyOf`.

```kotlin
Predicate.allOf(isActive, isVerified, hasMoney).evaluate(account)
Predicate.anyOf(rules).evaluate(account)
```

`Always` and `Never` hold for any value and for none, as `alwaysTrue` and
`alwaysFalse` of Guava. They are objects of `Predicate<Any?>`: a predicate takes
its value in, so one of `Any?` joins a predicate of any type, as `EmptyList` of
`List<Nothing>` is a list of any type.

```kotlin
val rule = if (isEnabled) isActive else Always
```

`Predicate.always<T>()` and `Predicate.never<T>()` give the same objects typed
as `Predicate<T>`; `isAlways()` and `isNever()` tell them from any other
predicate.

A connective with `Always` or `Never` knows the answer at once and builds no
new function: `isActive and Never` is `Never`, `isActive and Always` is
`isActive`, `isActive or Always` is `Always`, `!Always` is `Never`. `allOf`
skips `Always` and is `Never` as soon as one of the list is, `anyOf` the other
way round.

## Planned

- `BiPredicate<T, U>`: whether a pair of values holds, with the same connectives.
- Ready predicates: `isNull`, `isEqualTo`, `isIn` and the like.
- `implies` and `iff` over `Boolean`.
- Three-valued logic: true, false and unknown.
- The connectives on the laws of a Boolean algebra from `design/algebra`.
