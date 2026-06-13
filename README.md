[![](https://jitpack.io/v/T45K/kotlin-data-table.svg)](https://jitpack.io/#T45K/kotlin-data-table)

# Kotlin Data Table

Simple data table DSL for Kotlin.<br>
This is inspired by [Spock Data Tables](https://spockframework.org/spock/docs/2.3/data_driven_testing.html#data-tables).

## Install

Please refer to [JitPack page](https://jitpack.io/#T45K/kotlin-data-table/0.1.2).

### Maven

```pom.xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.T45K</groupId>
  <artifactId>kotlin-data-table</artifactId>
  <version>0.1.2</version>
</dependency>
```

### Gradle

```build.gradle.kts
import java.net.URI

repositories {
    maven { url = URI("https://jitpack.io") }
}

dependencies {
    implementation("com.github.T45K:kotlin-data-table:0.1.2")
}
```

## How to use

Please refer to [test cases](./src/test/kotlin/com/github/t45k/kotlin_data_table/TableTest.kt).

`tableToRow` converts table DSL to tuple of columns.<br>
It is destructive.

```kotlin
tableToRow {
  "Bob"   `|` 27 `|` Gender.MALE
  "Alice" `|` 34 `|` Gender.FEMALE
  "Alex"  `|`  1 `|` Gender.MALE
}.map { (name: String, age: Int, gender: Gender) -> Person(name, age, gender) }

listOf(
  Person("Bob", 27, Gender.MALE),
  Person("Alice", 34, Gender.FEMALE),
  Person("Alex", 1, Gender.MALE),
)
```

`tableToRowWithName` converts table DSL to tuple of columns by name.<br>
It is like `Map` structure, i.e., you can get value by name.

```kotlin
tableToRowWithName {
  "name"  `|` "age" `|` "gender" // column names are necessary in the first row
  "Bob"   `|`    27 `|` Gender.MALE
  "Alice" `|`    34 `|` Gender.FEMALE
  "Alex"  `|`     1 `|` Gender.MALE
}.map { Person(it["name"], it["age"], it["gender"]) } // get value by column name

listOf(
  Person("Bob", 27, Gender.MALE),
  Person("Alice", 34, Gender.FEMALE),
  Person("Alex", 1, Gender.MALE),
)
```

You can use multi-line string instead.<br>
Please note that it is your own responsibility to map string type to appropriate type.

```kotlin
strTableToRow(
  """
    Bob   |  27 | MALE
    Alice |  34 | FEMALE
    Alex  |   1 | MALE
  """.trimIndent()
).map { (name, age, gender) -> Person(name, age.toInt(), Gender.valueOf(gender)) }

strTableToRowWithName(
  """
    name  | age | gender
    Bob   |  27 | MALE
    Alice |  34 | FEMALE
    Alex  |   1 | MALE
  """.trimIndent()
).map { Person(it["name"], it["age"].toInt(), Gender.valueOf(it["gender"])) }
```

### JUnit 5 integration

`toDynamicTests` turns a table into JUnit 5 `DynamicTest`s, so you can drive a
`@TestFactory` directly &mdash; the closest experience to Spock's data tables.
`junit-jupiter-api` is required only for this helper and is declared as
`compileOnly`, so it is **not** forced onto consumers who do not use it.

```kotlin
@TestFactory
fun additions(): List<DynamicTest> = tableToRow {
  1 `|` 2 `|` 3
  4 `|` 5 `|` 9
}.toDynamicTests { (a: Int, b: Int, expected: Int) ->
  assertEquals(expected, a + b)
}
```

### Notes

- `null` cells are supported, e.g. `"Bob" `|` null`.
- Every row must have the same number of columns; otherwise an
  `IllegalArgumentException` is thrown with the offending row number.
- An empty body (or a header-only body for the `*WithName` variants) yields an
  empty list.
- Multi-line strings are split in an OS-independent way (`\n`, `\r\n` and `\r`).
- Positional reads use unchecked casts, so keeping the requested type consistent
  with the cell value is your responsibility.
