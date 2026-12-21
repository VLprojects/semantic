# semantic-design-add-predicate

A predicate of one value and of two, the connectives that join predicates
into new ones, a rewrite by the laws of logic and a name that a predicate
prints. Plain Kotlin; the order-free equality of a list comes from
`semantic-collection`.

- [Why](#why)
- [Quick start](#quick-start)
- [Examples](#examples)
- [Packages](#packages)
- [Predicate](#predicate)
- [Factories and ready predicates](#factories-and-ready-predicates)
- [Connectives](#connectives)
- [Projection](#projection)
- [Collections](#collections)
- [Simplify](#simplify)
- [Printing and equality](#printing-and-equality)
- [Predicate of two values](#predicate-of-two-values)
- [Complexity](#complexity)
- [What the module does not do](#what-the-module-does-not-do)
- [Planned](#planned)

## Why

A business rule is a condition: the account is active, verified and has
money. Written as one lambda with `&&`, it answers, but a reader of a log
sees a class name, a test cannot tell its parts, and two rules cannot be
joined without another lambda. Here a rule is a value: it is built from named
parts by connectives, prints the expression that built it and equals another
rule of the same parts.

The module is a part of Algebra-Driven Design, the `design/add` family: a
type is described by its operations and the laws they obey, and the code is
written to the laws. Predicates with `and`, `or` and `not` form a Boolean
algebra, so the laws of logic hold for them: `a and always` is `a`,
`a or (a and b)` is `a`, `not not a` is `a`. `simplify()` rewrites a
predicate by these laws, and the tests check that the rewrite answers as
the original.

## Quick start

```kotlin
dependencies {
    implementation("pro.vlprojects.semantic:semantic-design-add-predicate:$version")
}
```

```kotlin
import pro.vlprojects.semantic.design.add.predicate.unary.Predicate
import pro.vlprojects.semantic.design.add.predicate.unary.and
import pro.vlprojects.semantic.design.add.predicate.unary.not
import pro.vlprojects.semantic.design.add.predicate.unary.on

val isActive by Predicate<Account> { account -> account.isActive() }
val isVerified by Predicate<Account> { account -> account.isVerified() }
val isPositive by Predicate<BigDecimal> { amount -> amount.signum() > 0 }

val canWithdraw = isActive and isVerified and isPositive.on(Account::balance)

canWithdraw.evaluate(account)
accounts.filter(canWithdraw)
println(canWithdraw)
// unnamed predicate [isActive and isVerified and balance isPositive]
```

## Examples

A predicate fits where a condition of a domain is written more than once or
read by a person: the rules of a model, a check in a service, a filter of a
batch, a rule assembled from settings, a test. The examples share one model:

```kotlin
class Account(
    val id: AccountId,
    val status: Status,
    val currency: Currency,
    val balance: BigDecimal,
    val dailyLimit: BigDecimal,
    val verifiedAt: Instant?,
    val closedAt: Instant?,
)
```

### Rules of a model in one place

Each rule is declared once, named by its property, and the composite rules
are built from the simple ones:

```kotlin
object AccountRules {

    val isActive by Predicate.equalTo(Status.ACTIVE).on(Account::status)
    val isBlocked by Predicate.equalTo(Status.BLOCKED).on(Account::status)
    val isVerified by Predicate.notNullValue().on(Account::verifiedAt)
    val hasMoney by Predicate<BigDecimal> { amount -> amount.signum() > 0 }.on(Account::balance)
    val isMajor by Predicate.oneOf(RUB, USD, EUR).on(Account::currency)

    val canWithdraw by isActive and isVerified and hasMoney
}
```

The examples below import the rules of `AccountRules`.

```kotlin
println(AccountRules.isVerified)
// isVerified predicate [verifiedAt is not null]
println(AccountRules.canWithdraw)
// canWithdraw predicate [isActive and isVerified and hasMoney]
```

### A check in a service

A failed check names the rule it broke, so the log says why without a
debugger:

```kotlin
fun withdraw(account: Account, amount: BigDecimal) {
    check(canWithdraw(account)) { "Account cannot withdraw, [id: ${account.id}, rule: $canWithdraw]" }
    // ...
}
```

The rule does not say which of its parts failed; a list of rules does:

```kotlin
val rules = listOf(isActive, isVerified, hasMoney)
val failed = rules.filterNot { rule -> rule(account) }

log.info("Withdrawal is refused, [id: ${account.id}, failed: $failed]")
// Withdrawal is refused, [id: 42, failed: [isVerified predicate [verifiedAt is not null]]]
```

A rule chooses a branch as any `Boolean` does:

```kotlin
val fee = when {
    isMajor(account) -> Fee.STANDARD
    else -> Fee.CONVERSION
}

account.takeIf(canWithdraw)?.let(::withdrawAll)
```

### A batch

The functions of the standard library take a predicate as a lambda:

```kotlin
val (toNotify, skipped) = accounts.split(isActive and !hasMoney)

val majorIds = accounts
    .asSequence()
    .filter(isMajor)
    .map(Account::id)
    .toList()

val activeById = accountsById.filterValues(isActive)

pending.removeAll(isBlocked)
```

### A rule from settings

Rules switched on by settings join into one; `simplify()` drops the
`always()` of a switched-off rule, so the log shows only what applies:

```kotlin
fun eligibility(settings: EligibilitySettings): Predicate<Account> {
    val currency = when {
        settings.currencies.isEmpty() -> Predicate.always<Account>()
        else -> Predicate.oneOf(settings.currencies).on(Account::currency)
    }
    val verification = when {
        settings.requiresVerification -> isVerified
        else -> Predicate.always<Account>()
    }

    return (isActive and currency and verification).simplify()
}

println(eligibility(EligibilitySettings(currencies = emptyList(), requiresVerification = false)))
// isActive predicate [status is equal to ACTIVE]
println(eligibility(EligibilitySettings(currencies = listOf(RUB, USD), requiresVerification = true)))
// unnamed predicate [isActive and currency is in (RUB, USD) and isVerified]
```

A list of rules of any length joins with `allOf` or `anyOf`:

```kotlin
val rule = buildList {
    add(isActive)
    if (settings.requiresVerification) add(isVerified)
    if (settings.currencies.isNotEmpty()) add(Predicate.oneOf(settings.currencies).on(Account::currency))
}.let(Predicate.Factory::allOf)
```

### Types and nullable values

`instanceOf` checks the class of a value, `subtypeOf` a class itself, as a
scan of the classpath finds it:

```kotlin
val isCorporateDebtor = Predicate.instanceOf<CorporateAccount>() and !hasMoney

val eventTypes = scannedTypes.filter(Predicate.subtypeOf<DomainEvent>())
```

`nullValue()` and `notNullValue()` take a value of any type, so they check an
optional property with no lambda:

```kotlin
val isClosed by Predicate.notNullValue().on(Account::closedAt)
```

### A pair of values

A rule of two values takes both at once, as a payment takes an account and
an amount; `and` and `by` come from `predicate.binary`:

```kotlin
val hasEnoughMoney by BinaryPredicate<Account, BigDecimal> { account, amount -> account.balance >= amount }
val isWithinLimit by BinaryPredicate<Account, BigDecimal> { account, amount -> amount <= account.dailyLimit }

val canPay = hasEnoughMoney and isWithinLimit

val payable = payments.filter { payment -> canPay(account, payment.amount) }
```

### Tests

A rule equals the rule of the same parts, so a test compares the rule a
factory built with the one expected, and its string with the text a log
will show:

```kotlin
@Test
fun `eligibility checks the status and the verification`() {
    val rule = eligibility(EligibilitySettings(currencies = emptyList(), requiresVerification = true))

    assertEquals(isActive and isVerified, rule)
    assertEquals("unnamed predicate [isActive and isVerified]", rule.toString())
}
```

## Packages

| Package | What is there |
| --- | --- |
| `predicate` | `UnaryPredicate` and `BinaryPredicate`, aliases for a file that needs both |
| `predicate.unary` | `Predicate` of one value, its factories in `PredicateFactory`, the connectives in `PredicateExtensions`, `split` in `CollectionExtensions`, `simplify` in `SimplificationExtensions` |
| `predicate.unary.standard` | internal: ready predicates that answer by themselves |
| `predicate.unary.composite` | internal: connectives that take the answer from the answers of their operands |
| `predicate.unary.decorated` | internal: one predicate with its answer kept: `NamedPredicate` changes the description, `Projection` the value it takes |
| `predicate.binary` | `Predicate` of two values, laid out as `unary`, without `standard` values and `Projection` |

`Predicate` is a `fun interface`, so any lambda is one. What the factories
and the connectives build are internal classes of three sealed hierarchies,
as the private classes of `Predicates` in Guava: a user sees only
`Predicate`. The roots of the three extend `AbstractPredicate`, which
requires `equals` and `hashCode` and prints every one of them in one format.
A predicate is set apart by how it answers: by itself, from the answers of
other predicates, or with the answer of the one it holds.

![Predicate, AbstractPredicate and the three sealed branches under it, each class with the call that builds it](../../../docs/assets/predicate-hierarchy-light.svg#gh-light-mode-only)
![Predicate, AbstractPredicate and the three sealed branches under it, each class with the call that builds it](../../../docs/assets/predicate-hierarchy-dark.svg#gh-dark-mode-only)

## Predicate

```kotlin
public fun interface Predicate<in T> : (T) -> Boolean {
    public fun evaluate(target: T): Boolean
}
```

`evaluate` answers for a value; `invoke` calls it, so `isActive(account)`
works too. `T` is contravariant: a `Predicate<Any?>` stands for a
`Predicate<Account>`, and a predicate of a nullable type takes `null`.

A predicate delegated with `by` takes the name of its property, as
`by registering` does in Gradle; `Predicate.named` gives a name where there
is no property:

```kotlin
val isActive by Predicate<Account> { account -> account.isActive() }

rules.add(Predicate.named("hasNoDebt", Predicate<Account> { account -> account.debt.isZero() }))
```

A predicate can also be a class or an object that implements `Predicate`:
it prints its own `toString` inside an expression.

## Factories and ready predicates

The factories are in the companion `Predicate.Factory`. The ready predicates
follow `isNull`, `equalTo`, `in` and `instanceOf` of Guava and are named
after the condition, as in Hamcrest: `is` is kept for a check that answers
`Boolean`, and `in` is a keyword of Kotlin, so the values go to `oneOf`.

| Call | Holds for | Prints |
| --- | --- | --- |
| `always()` | any value | `always` |
| `never()` | no value | `never` |
| `nullValue()` | `null` | `is null` |
| `notNullValue()` | any value but `null` | `is not null` |
| `equalTo(value)` | a value equal to `value` | `is equal to RUB` |
| `oneOf(values)` | a value equal to one of `values` | `is in (RUB, USD)` |
| `instanceOf<R>()` | an instance of `R` | `is instance of CorporateAccount` |
| `subtypeOf<R>()` | a `KClass` of `R` or of its subtype | `is subtype of DomainEvent` |
| `named(name, predicate)` | what `predicate` holds for | `name` |
| `allOf(predicates)` | a value every predicate holds for | `a and b` |
| `anyOf(predicates)` | a value one of the predicates holds for | `a or b` |
| `noneOf(predicates)` | a value none of the predicates holds for | `not (a or b)` |

```kotlin
val hasNoDebt by Predicate.nullValue().on(Account::debt)
val isBlocked by Predicate.equalTo(Status.BLOCKED).on(Account::status)
val isMajor by Predicate.oneOf(RUB, USD, EUR).on(Account::currency)
val isCorporate by Predicate.instanceOf<CorporateAccount>()
val isEventType by Predicate.subtypeOf<DomainEvent>()
```

- `equalTo(null)` is `nullValue()`; `oneOf` of no values is `never()`, of one value `equalTo`.
- `oneOf` copies the values into a set: it answers in O(1) time, and a change of the collection after the call does not change it.
- `nullValue()`, `notNullValue()` and `instanceOf` are predicates of `Any?`, so they fit a predicate of any type.
- `subtypeOf` takes a type, not a value: `subtypeOf<DomainEvent>()` holds for `AccountOpened::class`, as `subtypeOf` of Guava, to filter the types a scan has found. `Int::class` is a subtype of `Number`.
- `always()` and `never()` are the same object for every type; `isAlways()` and `isNever()` tell them from any other predicate.

```kotlin
val rule = if (isEnabled) isActive else Predicate.always()
```

`allOf`, `anyOf` and `noneOf` take predicates as arguments or as an
`Iterable`. An empty list gives the neutral value: `true` for `allOf` and
`noneOf`, `false` for `anyOf`. A list of one gives the predicate itself.
`allOf` unfolds a conjunction among its arguments into its operands, `anyOf`
a disjunction; everything else, constants and repeats included, stays as
written until `simplify()`.

```kotlin
Predicate.allOf(isActive, isVerified, hasMoney).evaluate(account)
Predicate.anyOf(rules).evaluate(account)
```

## Connectives

`and`, `or`, `xor`, `implies` and `iff` are infix, `not` is the operator `!`.

```kotlin
val canWithdraw = isActive and isVerified
val isOpen = isActive or isPending
val isChanged = wasActive xor isActive
val needsPassport = isAdult implies hasPassport
val isConsistent = isResident iff Predicate.equalTo(RUB).on(Account::currency)
val isInactive = !isActive
```

| `a` | `b` | `a and b` | `a or b` | `a xor b` | `a implies b` | `a iff b` | `!a` |
| --- | --- | --- | --- | --- | --- | --- | --- |
| true | true | true | true | false | true | true | false |
| true | false | false | true | true | false | false | false |
| false | true | false | true | true | true | false | true |
| false | false | false | false | false | true | true | true |

What each connective evaluates:

| Connective | Evaluates |
| --- | --- |
| `and`, `allOf` | operands from the left up to the first that does not hold |
| `or`, `anyOf` | operands from the left up to the first that holds |
| `implies` | the second only when the first holds |
| `xor`, `iff` | both |
| `not`, `noneOf` | the operand; `noneOf` as `anyOf` |

`implies` holds unless the first holds and the second does not, as `implies`
in the contracts of Kotlin. `iff` holds when both hold or neither does: it
compares the answers of two predicates, where `equalTo` compares a value with
a value.

Infix functions of Kotlin have one precedence and group from the left:

| Written | Is |
| --- | --- |
| `a or b and c` | `(a or b) and c`, unlike `a or (b and c)` of `\|\|` and `&&` |
| `a implies b implies c` | `(a implies b) implies c`, unlike `a → (b → c)` of logic |
| `!a and b` | `(!a) and b`: a prefix operator binds first |

Put the parentheses where the order matters; the expression prints them, so
a log shows what was built:

```kotlin
println(isActive implies isVerified implies isOpen)
// unnamed predicate [(isActive implies isVerified) implies isOpen]
```

`and` and `or` unfold a conjunction or a disjunction on either side into
one list, so a chain of k of them copies k lists and costs O(k²) to build.
For many predicates, a list of rules, take `allOf` and `anyOf`, which gather
them in one pass.

## Projection

`on` evaluates a predicate over a property, as `Predicates.compose` of Guava:
a predicate of a property becomes a predicate of the value that holds it.

```kotlin
val hasMoney by isPositive.on(Account::balance)
val isMajor = Predicate.oneOf(RUB, USD).on(Account::currency)

println(hasMoney)
// hasMoney predicate [balance isPositive]
println(isMajor)
// unnamed predicate [currency is in (RUB, USD)]
```

The selector is called on every evaluation. A property reference prints its
name and equals the same reference written again, so two projections over
`Account::currency` are equal and `simplify()` joins them. A lambda selector
prints as `unnamed` and equals only itself.

## Collections

A predicate is a function `(T) -> Boolean`, as `Predicate` of Guava is a
`java.util.function.Predicate`, so the standard library takes it as it is.
The calls stay inline; `all` stops at the first mismatch, `any` and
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
```

`split` gives the targets the predicate holds for and the others, of an
`Iterable` or a `Sequence`, as `Enum.split_with` of Elixir:

```kotlin
val (active, inactive) = accounts.split(isActive)
```

## Simplify

A connective builds what it is given: `isActive and Predicate.never()` is a
conjunction of the two, `!!isActive` two negations, so a predicate prints as
it was written. `simplify()` rewrites it by the laws of logic, bottom up, as
`RexSimplify` of Calcite rewrites a condition and `rewrite` of Lucene a
query. It builds a new predicate and leaves the old one as it is.

```kotlin
val rule = isVerified and (isActive or Predicate.never()) and (hasMoney or (hasMoney and isActive))

println(rule.simplify())
// unnamed predicate [isVerified and isActive and hasMoney]
```

![A predicate as written and after simplify: never drops out of an or, an and absorbed by its sibling drops out, the or of one operand becomes the operand](../../../docs/assets/predicate-simplify-light.svg#gh-light-mode-only)
![A predicate as written and after simplify: never drops out of an or, an and absorbed by its sibling drops out, the or of one operand becomes the operand](../../../docs/assets/predicate-simplify-dark.svg#gh-dark-mode-only)

The rules, `a` and `b` for any predicates:

| Rule | Before | After |
| --- | --- | --- |
| Constants of `and` | `a and never`, `a and always` | `never`, `a` |
| Constants of `or` | `a or always`, `a or never` | `always`, `a` |
| Constants of `xor` | `a xor never`, `a xor always` | `a`, `not a` |
| Constants of `implies` | `never implies a`, `a implies always` | `always` |
| | `always implies a`, `a implies never` | `a`, `not a` |
| Constants of `iff` | `a iff always`, `a iff never` | `a`, `not a` |
| Negation | `not not a`, `not always`, `not never` | `a`, `never`, `always` |
| | `not nullValue()`, `not notNullValue()` | `notNullValue()`, `nullValue()` |
| | `not (a xor b)`, `not (a iff b)` | `a iff b`, `a xor b` |
| Idempotence | `a and a`, `a or a` | `a` |
| | `a xor a` | `never` |
| | `a implies a`, `a iff a` | `always` |
| Complement | `a and not a`, `a iff not a` | `never` |
| | `a or not a`, `a xor not a` | `always` |
| | `(a xor b) and (a iff b)`, `nullValue() and notNullValue()` | `never` |
| Absorption | `a or (a and b)`, `a and (a or b)` | `a` |
| Values in `or` | `equalTo(RUB) or equalTo(USD) or oneOf(EUR, RUB)` | `oneOf(RUB, USD, EUR)` |
| | `equalTo(RUB) or nullValue()` | `oneOf(RUB, null)` |
| Values in `and` | `equalTo(RUB) and oneOf(RUB, USD)` | `equalTo(RUB)` |
| | `equalTo(RUB) and equalTo(USD)`, `nullValue() and equalTo(1)` | `never` |
| Projections | `p.on(Account::currency) or q.on(Account::currency)` | `(p or q).on(Account::currency)`, simplified |
| | `p.on(selector)` where `p` simplifies to a constant | the constant |
| Nesting | `a and ((b and c) or never)` | `a and b and c` |

Values in an `or` fold into one `oneOf`, which answers in O(1) instead of
O(k); in an `and` they keep the values in common. Projections over one
property join under one projection, so the rules of values reach them too:

```kotlin
val isMajor = Predicate.equalTo(RUB).on(Account::currency) or
    hasMoney or
    Predicate.equalTo(USD).on(Account::currency)

println(isMajor.simplify())
// unnamed predicate [currency is in (RUB, USD) or hasMoney]
```

What `simplify()` keeps:

- **Order.** A repeated operand counts once, a merged one takes the place of the first operand it merges, the rest keep their order, so `and` and `or` evaluate in the order written.
- **Names.** A named predicate keeps its name and simplifies what it holds: `Predicate.named("canPay", isActive and isActive)` becomes `canPay predicate [isActive]`, and `named("isNone", isActive and never)` a named `never`.
- **Identity.** A predicate with nothing to simplify comes back as the same instance, and a simplified predicate is kept by the next `simplify()`.
- **Answers.** A simplified predicate answers as the original for every value.

Operands are compared by `equals`: two lambdas written alike stay two
operands.

## Printing and equality

A predicate prints as `name predicate [expression]`: the name it was given,
or `unnamed`, then the expression that built it.

- An operand prints its name, `unnamed` if it has none.
- An operand joined by a connective goes in parentheses; `not` and a leaf do not.
- A named lambda has no expression to print but `lambda`.
- A ready predicate prints in words, as in SQL; a projection puts the property first, so the expression reads as a sentence.
- A class of the user prints its `toString`.

The leaves of the examples are declared with `by`, as in the quick start.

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

A lambda that is not named and not inside a connective prints as Kotlin
prints it, a generated class name.

Join predicates with `and` and `or`, not with `&&` inside a lambda: the
library sees a lambda only from outside, so
`Predicate { account -> isActive.evaluate(account) && isVerified.evaluate(account) }`
answers the same but prints as one name and is not simplified. `&&` over the
fields of one value is fine: that is one condition, a leaf with a name of its
own.

Equality:

| Predicate | Equals |
| --- | --- |
| `and`, `or`, `xor`, `iff` | the same connective of the same operands in any order: `a and b` equals `b and a` |
| `implies` | the same operands in the same order |
| a chain of `and` or `or` | `allOf` or `anyOf` of its operands: `a and b and c` equals `Predicate.allOf(a, b, c)` |
| `named` | the same name over an equal predicate |
| `on` | an equal predicate over an equal selector |
| `equalTo`, `oneOf`, `instanceOf`, `subtypeOf` | the same call with equal arguments |
| a lambda | only itself |

Different connectives of the same operands are not equal and have different
hashes. A connective computes its hash once and keeps it, as `String` does.

## Predicate of two values

`binary.Predicate<T, U>` holds or not for a pair of values, as `BiPredicate`
of the JDK: a relation such as «the account can pay the amount». Both
predicates are named `Predicate` and told apart by the package; a file that
needs both takes the aliases `UnaryPredicate` and `BinaryPredicate`.

```kotlin
import pro.vlprojects.semantic.design.add.predicate.binary.Predicate
import pro.vlprojects.semantic.design.add.predicate.binary.and

val hasEnoughMoney by Predicate<Account, Money> { account, amount -> account.balance >= amount }
val isWithinLimit by Predicate<Account, Money> { account, amount -> amount <= account.dailyLimit }

val canPay = hasEnoughMoney and isWithinLimit

canPay.evaluate(account, amount)
canPay(account, amount)
println(canPay)
// unnamed binary predicate [hasEnoughMoney and isWithinLimit]
```

What it shares with the predicate of one value and what it lacks:

| | Unary | Binary |
| --- | --- | --- |
| `evaluate`, `invoke`, `by`, `named` | yes | yes |
| `always()`, `never()`, `isAlways()`, `isNever()` | yes | yes |
| `allOf`, `anyOf`, `noneOf` | yes | yes |
| `and`, `or`, `xor`, `implies`, `iff`, `!` | yes | yes |
| `nullValue`, `notNullValue`, `equalTo`, `oneOf`, `instanceOf`, `subtypeOf` | yes | no |
| `on` | yes | no |
| `split` | yes | no |
| `simplify`: constants, negation, idempotence, complement, absorption | yes | yes |
| `simplify`: values and projections | yes | no |
| prints as | `name predicate [expression]` | `name binary predicate [expression]` |

## Complexity

n is the number of predicates in the tree, k the operands of one connective,
m the operands of a connective nested in it, v the values of `oneOf`.

| Operation | Time | Memory |
| --- | --- | --- |
| `evaluate` of a ready predicate | O(1); `instanceOf` and `subtypeOf` O(1) by the JVM | O(1) |
| `evaluate` of `and`, `or`, `allOf`, `anyOf` | best O(1), worst O(k) evaluations of operands | O(1) |
| `allOf`, `anyOf`, `noneOf` | O(k) | O(k) |
| a chain of k `and` or `or` | O(k²) | O(k) for the result |
| `oneOf` | O(v) | O(v) |
| `equals` of a connective | O(k) expected; O(1) once the hashes are kept and differ | O(k) |
| `hashCode` of a connective | O(k) once, then O(1) | O(1) |
| `simplify` | best O(1), average O(n), worst O(n²) | best O(1), worst O(n) |
| absorption in `simplify` | O(k * m) per connective | O(k) |
| `split` | O(n) for n targets | O(n) |

## What the module does not do

- **No proof.** `simplify()` applies the rules above, bottom up, once each pass. It does not search for the shortest form, build a normal form or tell that two predicates hold for the same values: `a and b` and `not (not a or not b)` stay apart.
- **No look inside a lambda.** A lambda is a leaf: the library neither prints nor simplifies what is inside it, and two lambdas written alike are not equal.
- **No reasons.** A predicate answers `true` or `false`; it does not say which operand failed. Messages and errors belong to the modules that use predicates.
- **No translation.** A predicate is evaluated in memory, not turned into SQL, a query of Spring Data or a JSON filter.
- **No mutation.** Every predicate is immutable; `simplify()` and the connectives build new ones.

## Planned

- `predicate.binary`: the ready `equal()`, a projection of both values, and bridges to the predicate of one value: fixing one value, lifting a predicate of one value to one of two.
- The modules that use a predicate: `Specification` of `semantic-ddd`, the invariants of `semantic-dbc` and the rules of `semantic-rule`.
- A predicate as a Boolean algebra of `semantic-design-add-structure`, and the laws of logic checked by the laws module in the tests of this one.
