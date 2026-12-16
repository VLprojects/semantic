# semantic-idiom-predicate

A predicate of one value and of two, the connectives that join predicates
into new ones, and a name that a predicate prints. Plain Kotlin; the order-free equality of a list comes
from `semantic-helper`.

| Package | What is there |
| --- | --- |
| `predicate` | `UnaryPredicate` and `BinaryPredicate`, aliases for a file that needs both |
| `predicate.unary` | `Predicate` of one value, its factories in `PredicateFactory`, the connectives in `PredicateExtensions` |
| `predicate.unary.standard` | internal: ready predicates that answer by themselves — `Always`, `Never`, `IsNull`, `IsNotNull`, `Equality`, `Membership`, `InstanceOf`, `SubtypeOf` |
| `predicate.unary.composite` | internal: connectives that take the answer from the answers of their operands — `Conjunction`, `Disjunction`, `ExclusiveDisjunction`, `Implication`, `Equivalence`, `Negation` |
| `predicate.unary.decorated` | internal: one predicate with its answer kept — `NamedPredicate` changes the description, `Projection` the value it takes |
| `predicate.binary` | `Predicate` of two values, its factories and connectives, laid out as in `unary` |

`Predicate` stays a `fun interface`, so any lambda is one. What the factories
and the connectives build are internal classes of three sealed hierarchies,
as the private classes of `Predicates` in Guava: a user sees only `Predicate`.
The roots of the three extend `AbstractPredicate`, which requires `equals` and
`hashCode` and prints every one of them in one format. A predicate is set
apart by how it answers: by itself, from the answers of other predicates, or
with the answer of the one it holds.

## Predicate

```kotlin
val isPositive by Predicate<BigDecimal> { amount -> amount.signum() > 0 }
val isActive by Predicate<Account> { account -> account.isActive() }

isActive.evaluate(account)
```

A predicate delegated with `by` takes the name of its property, as
`by registering` does in Gradle; `Predicate.named` gives a name where there is
no property:

```kotlin
rules.add(Predicate.named("hasNoDebt") { account: Account -> account.debt.isZero() })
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

`implies` holds unless the first holds and the second does not, as `implies`
in the contracts of Kotlin; it stops when the first does not hold. `iff` holds
when both hold or neither does: it compares the answers of two predicates,
where `equalTo` compares a value with a value.

```kotlin
val needsPassport = isAdult implies hasPassport
val isConsistent = isResident iff Predicate.equalTo(RUB).on(Account::currency)
```

Infix functions of Kotlin group from the left, so `a implies b implies c` is
`(a implies b) implies c`, unlike `a → (b → c)` of logic: put the parentheses
in a chain of `implies`. `not` turns `xor` into `iff` and back.

`on` evaluates a predicate over a property, as `Predicates.compose` of Guava:

```kotlin
val hasMoney = isPositive.on(Account::balance)
```

`Predicate.allOf`, `Predicate.anyOf` and `Predicate.noneOf` join a list of
predicates, given as arguments or as an `Iterable`. An empty list gives the
neutral value: `true` for `allOf` and `noneOf`, `false` for `anyOf`.

```kotlin
Predicate.allOf(isActive, isVerified, hasMoney).evaluate(account)
Predicate.anyOf(rules).evaluate(account)
```

Every `and` copies the operands it has gathered, so a chain of k of them costs
O(k²) to build; for many predicates, a list of rules, take `allOf` and
`anyOf`, which gather them in one pass.

## Ready predicates

As `isNull`, `equalTo`, `in` and `instanceOf` of Guava, named after the
condition as in Hamcrest: `is` is kept for a check that answers `Boolean`, and
`in` is a keyword of Kotlin, so the values go to `oneOf`.

```kotlin
val hasNoDebt = Predicate.nullValue().on(Account::debt)
val isBlocked = Predicate.equalTo(Status.BLOCKED).on(Account::status)
val isMajor = Predicate.oneOf(RUB, USD, EUR).on(Account::currency)
val isCorporate = Predicate.instanceOf<CorporateAccount>()
val isEventType = Predicate.subtypeOf<DomainEvent>()
```

`equalTo(null)` is `nullValue`, `oneOf` of no values is `never` and of one value
`equalTo`, `not nullValue` is `notNullValue`. `oneOf` copies the values into a set:
it answers in O(1) time, and a change of the collection after the call does
not change it. `nullValue`, `notNullValue` and `instanceOf` are predicates of
`Any?`, so they fit a predicate of any type. `subtypeOf` takes a type, not a
value: `subtypeOf<DomainEvent>()` holds for `AccountOpened::class`, as
`subtypeOf` of Guava, to filter the types a scan has found.

## Always and never

`Predicate.always()` and `Predicate.never()` hold for any value and for none,
as `alwaysTrue` and `alwaysFalse` of Guava; `isAlways()` and `isNever()` tell
them from any other predicate.

```kotlin
val rule = if (isEnabled) isActive else Predicate.always()
```

A connective with one of them knows the answer at once and builds nothing new:
`isActive and Predicate.never()` is `never`, `isActive and Predicate.always()`
is `isActive`, `isActive or Predicate.always()` is `always`. `allOf` skips
`always` and is `never` as soon as one of the list is, `anyOf` the other way
round. A double negation is the predicate itself.

A predicate joined with itself, or with an equal one, knows the answer too:
`a and a` and `a or a` are `a`, `a xor a` is `never`, `a implies a` and
`a iff a` are `always`. `allOf` and `anyOf` drop a repeated operand and keep
the order of the rest, so `allOf(a, b, a)` is `a and b` and evaluates `a`
once. A lambda equals only itself: two lambdas written alike stay two operands.

## Printing and equality

A predicate prints as `name predicate [expression]`: the name it was given,
or `unnamed`, then the expression that built it. Inside the expression an
operand prints its name, `unnamed` if it has none, and an operand joined by a
connective goes in parentheses; a named lambda has no expression to print but `lambda`.
The ready predicates print in words, as in SQL, and a predicate over a
property puts the property first, so the expression reads as a sentence.

```kotlin
println(isActive)
// isActive predicate [lambda]
println(isActive and isVerified and isPositive.on(Account::balance))
// unnamed predicate [isActive and isVerified and balance isPositive]
println(Predicate.named("canWithdraw", Predicate.noneOf(isBlocked, isFrozen)))
// canWithdraw predicate [not (isBlocked or isFrozen)]
println(isActive and Predicate { account: Account -> account.debt.isZero() })
// unnamed predicate [isActive and unnamed]
println(Predicate.oneOf(RUB, USD).on(Account::currency))
// unnamed predicate [currency is in (RUB, USD)]
```

Join predicates with `and` and `or`, not with `&&` inside a lambda: the
library sees a lambda only from outside, so `Predicate { account ->
isActive.evaluate(account) && isVerified.evaluate(account) }` answers the same
but prints as one name. `&&` over the
fields of one value is fine: that is one condition, a leaf with a name of its
own.

A chain of `and` is one conjunction, a chain of `or` one disjunction, so
`a and b and c` equals `Predicate.allOf(a, b, c)`. The order of the operands
does not matter: `a and b` equals `b and a`. A lambda equals only itself.

## Predicate of two values

`binary.Predicate<T, U>` holds or not for a pair of values, as `BiPredicate`
of the JDK: a relation such as «the account can pay the amount». Both
predicates are named `Predicate` and told apart by the package; a file that
needs both takes the aliases `UnaryPredicate` and `BinaryPredicate`.

```kotlin
val hasEnoughMoney by Predicate<Account, Money> { account, amount -> account.balance >= amount }
val isWithinLimit by Predicate<Account, Money> { account, amount -> amount <= account.dailyLimit }

val canPay = hasEnoughMoney and isWithinLimit
canPay.evaluate(account, amount)
println(canPay)
// unnamed binary predicate [hasEnoughMoney and isWithinLimit]
```

The factories, the connectives, the simplifications, printing and equality are
those of the predicate of one value.

## Planned

- The laws of logic: `a and not a` is `never`, `a or (a and b)` is `a`.
- `predicate.binary`: the ready `equal()`, a projection of both values, and bridges to the predicate of one value: fixing one value, lifting a predicate of one value.

### Optimizations

What a predicate of the library knows of its meaning lets it answer faster
than a lambda can, as a query optimizer folds `x = 1 or x = 2` into
`x in (1, 2)`:

- `anyOf` of `equalTo` over the same value folds into one `oneOf`: O(1) instead of O(k).
- `allOf` of `equalTo` with different values is `never`, and of `equalTo(x)` with `oneOf(set)` either `equalTo(x)` or `never`, found once when it is built.
