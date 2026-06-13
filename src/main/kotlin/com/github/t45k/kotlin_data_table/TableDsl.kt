package com.github.t45k.kotlin_data_table

/**
 * Restricts the implicit-receiver scope of the data-table DSL.
 *
 * Because the `|` operator is declared as an extension on [Any], it could
 * accidentally be resolved against an outer receiver when this DSL is nested
 * inside another one. Marking the DSL receiver with [DslMarker] prevents that.
 */
@DslMarker
annotation class DataTableDsl

/**
 * Builder shared by [tableToRow] and [tableToRowWithName].
 *
 * Rows are written with the `|` infix notation. The first `|` of every line
 * starts a new row, while the remaining `|` of the same line append cells to
 * the current row.
 */
@DataTableDsl
class TableDsl internal constructor() {
    private var lastRow: TableRow? = null
    private val rows: MutableList<TableRow> = mutableListOf()

    /**
     * Starts a new row with [this] and [other] as its first two cells.
     *
     * `null` cells are supported, so `"Bob" `|` null` is valid.
     */
    infix fun Any?.`|`(other: Any?): TableRow {
        lastRow?.let { rows += it }
        return TableRow(mutableListOf(this, other)).also { lastRow = it }
    }

    internal fun build(): List<TableRow> = lastRow?.let { rows + it } ?: emptyList()
}

/**
 * Verifies that every row in [rows] has the same number of columns.
 *
 * @throws IllegalArgumentException if a row has a different column count, the
 * message points at the offending (1-based) row number.
 */
internal fun requireUniformColumns(rows: List<List<Any?>>) {
    if (rows.isEmpty()) return
    val expected = rows.first().size
    rows.forEachIndexed { index, row ->
        require(row.size == expected) {
            "All rows must have the same number of columns: " +
                "row ${index + 1} has ${row.size} column(s), but expected $expected."
        }
    }
}
