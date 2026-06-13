package com.github.t45k.kotlin_data_table

import org.junit.jupiter.api.DynamicTest

/**
 * Turns each element of this list into a JUnit 5 [DynamicTest], so that a data
 * table can directly drive a `@TestFactory` — the closest experience to Spock's
 * data tables.
 *
 * ```
 * @TestFactory
 * fun additions(): List<DynamicTest> = tableToRow {
 *     1 `|` 2 `|` 3
 *     4 `|` 5 `|` 9
 * }.toDynamicTests { (a: Int, b: Int, expected: Int) ->
 *     assertEquals(expected, a + b)
 * }
 * ```
 *
 * Requires `org.junit.jupiter:junit-jupiter-api` on the classpath (provided as
 * `compileOnly`, so it adds no transitive dependency to consumers).
 *
 * @param displayName builds the test name from the zero-based index and the
 * element; by default it is `"[<1-based index>] <element>"`.
 * @param test the assertion(s) to run for each element.
 */
fun <T> List<T>.toDynamicTests(
    displayName: (index: Int, element: T) -> String = { index, element -> "[${index + 1}] $element" },
    test: (T) -> Unit,
): List<DynamicTest> = mapIndexed { index, element ->
    DynamicTest.dynamicTest(displayName(index, element)) { test(element) }
}
