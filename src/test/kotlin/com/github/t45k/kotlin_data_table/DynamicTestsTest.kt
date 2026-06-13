package com.github.t45k.kotlin_data_table

import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DynamicTestsTest {

    @TestFactory
    fun additions(): List<DynamicTest> = tableToRow {
        // @formatter:off
        1 `|` 2 `|`  3
        4 `|` 5 `|`  9
        7 `|` 8 `|` 15
        // @formatter:on
    }.toDynamicTests { (a: Int, b: Int, expected: Int) ->
        assertEquals(expected, a + b)
    }

    @Test
    fun `toDynamicTests builds one test per row with readable names`() {
        val tests = tableToRow {
            "Bob" `|` 27
            "Alice" `|` 34
        }.toDynamicTests { /* no-op */ }

        assertEquals(2, tests.size)
        assertTrue(tests[0].displayName.startsWith("[1]"))
        assertTrue(tests[1].displayName.startsWith("[2]"))
    }

    @Test
    fun `toDynamicTests accepts a custom display name`() {
        val tests = tableToRow {
            "Bob" `|` 27
        }.toDynamicTests(displayName = { _, row -> "person ${row.get<String>(0)}" }) { }

        assertEquals("person Bob", tests[0].displayName)
    }
}
