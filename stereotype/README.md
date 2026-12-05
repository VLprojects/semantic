# stereotype

The roles of the classes of a service, in a catalog that tools read: a layer,
an aggregate, an exception of a layer. A role is marked with `@Stereotype`,
and the build puts the catalog of the roles into the JAR. The format of the
catalog is the one of [jMolecules](https://github.com/xmolecules/jmolecules),
so Spring Tools shows our roles next to the ones it knows.

The core holds the annotation, the KSP processor writes the catalog. The
layers of the layered architectures are the first roles in it.

## Where it helps

The annotations of the library mean nothing to a tool. What a tool reads is
the catalog, so every benefit below comes from it.

### Claude Code, Codex and Copilot CLI

The main one. Spring Tools ships an
[agent plugin](https://github.com/spring-projects/spring-tools/tree/main/agent-plugins/spring-tools):
the Spring Tools language server running as an MCP server for the agent, with
skills on top of it. It runs on its own, without an IDE, so it works next to
IntelliJ IDEA as well. Its `architecture` skill answers from the logical
structure of the project, grouped by stereotypes:

| Question to the agent | MCP tool |
| --- | --- |
| show the architecture of the project | `getLogicalStructure`: modules, then groups of stereotypes, then classes |
| which roles does the project have | `getStereotypesList`, with the custom ones of the catalogs |
| list the classes of the business layer | `findComponentsByStereotype` |
| which classes have two roles | `getListOfComponentsAndTheirStereotypes` |
| what did this refactoring move | `getLogicalStructureChanges`: classes added, removed and moved since the last commit or a captured baseline |

So the agent learns the architecture of a service from the index, without
reading every file, and checks that a refactoring kept the classes in their
layers. The `spring-reviewer` agent of the plugin uses the same tools in a
review of the current changes.

```bash
claude plugin marketplace add https://cdn.spring.io/spring-tools/release/claude-plugins/marketplace.json
claude plugin install spring-tools@spring-tools-marketplace
```

The server needs Java 21 and Node.js 22. It indexes compiled classes with
Jandex and reindexes the project after a change of Kotlin sources.

### VS Code, Cursor and Eclipse

Spring Tools 5 shows the
[Logical Structure](https://spring.io/blog/2025/11/28/towards-spring-tools-5-part2/)
view: the classes of a project grouped by stereotypes instead of files and
folders. IntelliJ IDEA has no such view: Spring Tools is not made for it, and
neither its Spring support nor the
[jMolecules plugin](https://github.com/xmolecules/jmolecules-intellij-plugin)
reads the catalogs.

### Own checks

The `jmolecules-stereotype` library of
[jmolecules-integrations](https://github.com/xmolecules/jmolecules-integrations/tree/main/jmolecules-stereotype)
reads the catalogs on the classpath and says which stereotypes a class has: a
test or a report of a project can build on it.

## Why the files are named after jMolecules

A tool looks for the catalog at two fixed paths, and there is no setting to
change them:

- `META-INF/jmolecules-stereotypes.json`: the stereotypes;
- `META-INF/jmolecules-stereotype-groups.json`: the groups.

Both are constants of
[`CatalogSource`](https://github.com/xmolecules/jmolecules-integrations/blob/main/jmolecules-stereotype/src/main/java/org/jmolecules/stereotype/catalog/support/CatalogSource.java)
in `jmolecules-stereotype`, the library that reads the catalogs. The language
server of Spring Tools takes the same constants in
[`ProjectBasedCatalogSource`](https://github.com/spring-projects/spring-tools/blob/main/headless-services/spring-boot-language-server/src/main/java/org/springframework/ide/vscode/boot/java/stereotypes/ProjectBasedCatalogSource.java):
it opens these two files in the output folders of the project and in every
JAR of its classpath, and nothing else. A catalog under another name is never
found. Spring Tools does not see our `@Stereotype` either: it knows only
`org.jmolecules.stereotype.Stereotype`.

So the name of the file is the format, the way `META-INF/services` is for
`ServiceLoader`. Everything a person sees is ours: the identifiers of the
stereotypes and groups start with `semantic`, and the names in the tree are
our names. jMolecules itself is not a dependency, and JSON takes no comments,
so the reason lives here.

## The core

Package `pro.vlprojects.semantic.stereotype` of `semantic-stereotype`:

| Property of `@Stereotype` | What it is |
| --- | --- |
| `id` | the key of the stereotype in the catalog; when empty, the fully qualified name without `pro.vlprojects.` |
| `name` | the name a person sees in a tree or a document |
| `groups` | the identifiers of the groups the stereotype belongs to |
| `priority` | the order of the stereotypes of one class, the lower first: DDD 0–30, layers 100, exceptions of layers 200, technical roles 300 |
| `inherited` | whether the subtypes of a marked type take the stereotype too |

The names of the properties are the ones of the annotation of jMolecules. The
processor copies them into the fields of the catalog, `name` into
`displayName`. It builds the `assignments` of a stereotype from the
place of the annotation: `@` and the name of an annotation, the name of a class.

```kotlin
@Stereotype(
    name = "Business layer",
    groups = ["semantic.architecture.layered.three"],
    priority = 100,
)
@Layer(dependsOn = [DataLayer::class])
annotation class BusinessLayer
```

A module with stereotypes declares its own groups in its
`META-INF/jmolecules-stereotype-groups.json`, as every module of jMolecules
does: `architecture.layered` in `jmolecules-layered-architecture`, `events`
in `jmolecules-events`. There is no root group: a dot in an identifier is a
namespace, not a parent. A group has a `displayName`, a `priority` and a
`type`, the category of its stereotypes:

| Type | Stereotypes |
| --- | --- |
| `architecture` | styles and layers: layered, onion, hexagonal, CQRS |
| `design` | the model: DDD, events |
| `technical` | the roles of a framework: Spring, JPA; the default |

```json
{
  "groups": {
    "semantic.architecture.layered.three": {
      "displayName": "Three-layer architecture",
      "type": "architecture",
      "priority": 30
    }
  }
}
```

## The processor

`StereotypeProcessorProvider` of `semantic-stereotype-ksp` is a KSP processor,
the Kotlin counterpart of `jmolecules-apt`. It finds every type marked with
`@Stereotype` and writes all of them to one
`META-INF/jmolecules-stereotypes.json` of the module, sorted by identifier. A
module without stereotypes gets no file. Two stereotypes with one identifier
fail the build, and so does a stereotype on a local class. A nested type is
assigned by its binary name, `Outer$Inner`, the one a tool reads from the
class file. The groups stay in the file a module writes by hand: the
processor, like `jmolecules-apt`, does not write them.

A module of the library applies the `semantic.stereotype` convention plugin,
which does the same. A service applies KSP itself:

```kotlin
plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    implementation("pro.vlprojects.semantic:semantic-stereotype")
    ksp("pro.vlprojects.semantic:semantic-stereotype-ksp")
}
```

## Modules

Group `pro.vlprojects.semantic`:

| Artifact | For | Depends on |
| --- | --- | --- |
| `semantic-stereotype` | any JVM code: the `@Stereotype` mark of a role | nothing |
| `semantic-stereotype-ksp` | the build of a module with roles: the catalog of its stereotypes | `semantic-stereotype`, KSP API, Jackson |
