# semantic-design-add-predicate

A predicate of one value and of two, the connectives that join predicates
into new ones, and a name that a predicate prints. Plain Kotlin; the order-free equality of a list comes
from `semantic-helper`.

| Package | What is there |
| --- | --- |
| `predicate` | `UnaryPredicate` and `BinaryPredicate`, aliases for a file that needs both |
| `predicate.unary` | `Predicate` of one value, its factories in `PredicateFactory`, the connectives in `PredicateExtensions`, `simplify` and its rules in `SimplificationExtensions` |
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
in a chain of `implies`.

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
`equalTo`. `oneOf` copies the values into a set:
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

## Simplify

A connective builds what it is given: `isActive and Predicate.never()` is a
conjunction of the two, `!!isActive` two negations, so a predicate prints as
it was written. `simplify()` rewrites it by the laws of logic, bottom up, as
`RexSimplify` of Calcite rewrites a condition and `rewrite` of Lucene a query;
it builds a new predicate and leaves the old one as it is.

```kotlin
val rule = isActive or (isActive and isVerified) or Predicate.never()
println(rule.simplify())
// isActive predicate [lambda]
```

- Constants: `a and never` is `never`, `a and always` is `a`, `a or always` is `always`, `a xor always` is `not a`; a projection of a constant is the constant.
- Negation: `not not a` is `a`, `not always` is `never`, `not nullValue` is `notNullValue`, `not (a xor b)` is `a iff b`.
- Idempotence: `a and a` and `a or a` are `a`, `a xor a` is `never`, `a implies a` and `a iff a` are `always`; a repeated operand counts once and the rest keep their order.
- Complement: `a and not a` is `never`, `a or not a` is `always`.
- Absorption: `a or (a and b)` and `a and (a or b)` are `a`.
- Values: `equalTo` and `oneOf` in an `or` fold into one `oneOf`, which answers in O(1) instead of O(k); in an `and` they keep the values in common, so `equalTo(RUB) and equalTo(USD)` is `never`.
- Projections: predicates over one property join under one projection, so the rules above reach them too.

```kotlin
val isMajor = Predicate.equalTo(RUB).on(Account::currency) or Predicate.equalTo(USD).on(Account::currency)
println(isMajor.simplify())
// unnamed predicate [currency is in (RUB, USD)]
```

A named predicate keeps its name and simplifies what it holds. Operands are
equal by `equals`: two lambdas written alike stay two operands. A pass takes
O(n) for n predicates of the tree, and absorption O(k * m) for k operands of m
operands each.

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

## Collections

A predicate is a function `(T) -> Boolean`, as `Predicate` of Guava is a
`java.util.function.Predicate`, so the standard library takes it as it is.
The calls stay inline, `all` stops at the first mismatch, `any` and
`firstOrNull` at the first match, a sequence is filtered lazily:

```kotlin
accounts.all(isActive)
accounts.any(isActive and isVerified)
accounts.none(isBlocked)
accounts.count(isActive)
accounts.filter(isActive)
accounts.filterNot(isActive)
accounts.firstOrNull(isActive)
accounts.asSequence().filter(isActive)
isActive(account)
```

`splitWith` gives the matching targets and the others, as `Enum.split_with`
of Elixir:

```kotlin
val (active, inactive) = accounts.splitWith(isActive)
```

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

The factories, the connectives, `simplify` but the rules of values and projections, printing and equality are
those of the predicate of one value.

## Planned

- `predicate.binary`: the ready `equal()`, a projection of both values, and bridges to the predicate of one value: fixing one value, lifting a predicate of one value.
