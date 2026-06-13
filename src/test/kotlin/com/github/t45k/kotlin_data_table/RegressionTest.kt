package com.github.t45k.kotlin_data_table

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertNotEquals

class RegressionTest {

    // --- equals / hashCode are compared by value (previously broken by a wrong cast) ---

    @Test
    fun `tableToRow rows are compared by value`() {
        val a = tableToRow { "Bob" `|` 27 `|` true }
        val b = tableToRow { "Bob" `|` 27 `|` true }
        val c = tableToRow { "Bob" `|` 28 `|` true }

        assertEquals(a, b)
        assertEquals(a.first(), b.first())
        assertEquals(a.first().hashCode(), b.first().hashCode())
        assertNotEquals(a, c)
    }

    @Test
    fun `tableToRowWithName rows are compared by value`() {
        val a = tableToRowWithName {
            "name" `|` "age"
            "Bob" `|` 27
        }
        val b = tableToRowWithName {
            "name" `|` "age"
            "Bob" `|` 27
        }

        assertEquals(a, b)
        assertEquals(a.first(), b.first())
        assertEquals(a.first().hashCode(), b.first().hashCode())
    }

    @Test
    fun `strTableToRow rows are compared by value`() {
        assertEquals(strTableToRow("Bob | 27"), strTableToRow("Bob | 27"))
        assertNotEquals(strTableToRow("Bob | 27"), strTableToRow("Bob | 28"))
    }

    @Test
    fun `strTableToRowWithName rows are compared by value`() {
        val table = """
            name | age
            Bob  | 27
        """.trimIndent()
        assertEquals(strTableToRowWithName(table), strTableToRowWithName(table))
    }

    // --- OS-independent line splitting (previously broke on Windows CRLF) ---

    @Test
    fun `strTableToRow handles CRLF line endings`() {
        val table = "Bob | 27\r\nAlice | 34\r\nAlex | 1"
        val rows = strTableToRow(table)

        assertEquals(3, rows.size)
        val (name, age) = rows.first()
        assertEquals("Bob", name)
        assertEquals("27", age)
    }

    @Test
    fun `strTableToRowWithName handles CRLF line endings`() {
        val table = "name | age\r\nBob | 27\r\nAlice | 34"
        val rows = strTableToRowWithName(table)

        assertEquals(2, rows.size)
        assertEquals("Bob", rows[0]["name"])
        assertEquals("34", rows[1]["age"])
    }

    // --- empty / header-only inputs no longer throw ---

    @Test
    fun `empty inputs yield empty lists`() {
        assertEquals(emptyList(), tableToRow { })
        assertEquals(emptyList(), tableToRowWithName { })
        assertEquals(emptyList(), strTableToRow(""))
        assertEquals(emptyList(), strTableToRowWithName(""))
    }

    @Test
    fun `header-only inputs yield empty lists`() {
        assertEquals(emptyList(), tableToRowWithName { "name" `|` "age" })
        assertEquals(emptyList(), strTableToRowWithName("name | age"))
    }

    // --- null cell support ---

    @Test
    fun `tableToRow supports null cells`() {
        val rows = tableToRow {
            "Bob" `|` null
            "Alice" `|` 34
        }

        assertEquals(2, rows.size)
        val (name: String, age: Int?) = rows[0]
        assertEquals("Bob", name)
        assertNull(age)
    }

    @Test
    fun `tableToRowWithName supports null cells`() {
        val rows = tableToRowWithName {
            "name" `|` "age"
            "Bob" `|` null
        }

        assertEquals("Bob", rows[0]["name"])
        assertNull(rows[0]["age"])
    }

    // --- column-count validation ---

    @Test
    fun `tableToRow rejects ragged rows`() {
        assertFailsWith<IllegalArgumentException> {
            tableToRow {
                "a" `|` "b" `|` "c"
                "d" `|` "e"
            }
        }
    }

    @Test
    fun `tableToRowWithName rejects rows that do not match the header`() {
        assertFailsWith<IllegalArgumentException> {
            tableToRowWithName {
                "x" `|` "y" `|` "z"
                1 `|` 2
            }
        }
    }

    @Test
    fun `strTableToRow rejects ragged rows`() {
        assertFailsWith<IllegalArgumentException> {
            strTableToRow(
                """
                a | b | c
                d | e
                """.trimIndent()
            )
        }
    }

    @Test
    fun `tableToRowWithName rejects non-String header`() {
        assertFailsWith<IllegalArgumentException> {
            tableToRowWithName {
                "name" `|` 1
                "Bob" `|` 2
            }
        }
    }

    // --- helpful errors for unknown columns ---

    @Test
    fun `tableRowWithName get reports unknown column`() {
        val row = tableToRowWithName {
            "name" `|` "age"
            "Bob" `|` 27
        }.first()

        assertFailsWith<IllegalArgumentException> { row.get<String>("unknown") }
    }

    @Test
    fun `strTableRowWithName get reports unknown column`() {
        val row = strTableToRowWithName(
            """
            name | age
            Bob  | 27
            """.trimIndent()
        ).first()

        assertFailsWith<NoSuchElementException> { row["unknown"] }
    }
}
