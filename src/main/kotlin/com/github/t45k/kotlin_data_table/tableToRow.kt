package com.github.t45k.kotlin_data_table

/**
 * Converts the data-table [dsl] into a list of [TableRow], one per line.
 *
 * ```
 * tableToRow {
 *     "Bob"   `|` 27 `|` Gender.MALE
 *     "Alice" `|` 34 `|` Gender.FEMALE
 * }.map { (name: String, age: Int, gender: Gender) -> Person(name, age, gender) }
 * ```
 *
 * An empty body yields an empty list.
 *
 * @throws IllegalArgumentException if the rows do not all have the same number
 * of columns.
 */
fun tableToRow(dsl: TableDsl.() -> Unit): List<TableRow> {
    val rows = TableDsl().apply(dsl).build()
    requireUniformColumns(rows.map { it.values })
    return rows
}

/**
 * A single row of a data table.
 *
 * Cells can be read positionally either through destructuring
 * (`component1`..`component10`, i.e. up to ten columns) or through [get].
 *
 * Reads are unchecked casts: keeping the requested type consistent with the
 * actual cell value is the caller's responsibility, mirroring the dynamic
 * nature of a data table. A wrong type results in a [ClassCastException] at the
 * call site.
 */
class TableRow internal constructor(internal val values: MutableList<Any?>) {
    /** Appends [other] as the next cell of this row. */
    infix fun `|`(other: Any?): TableRow {
        values += other
        return this
    }

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component1(): T = values[0] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component2(): T = values[1] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component3(): T = values[2] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component4(): T = values[3] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component5(): T = values[4] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component6(): T = values[5] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component7(): T = values[6] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component8(): T = values[7] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component9(): T = values[8] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> component10(): T = values[9] as T

    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(index: Int): T = values[index] as T

    override fun toString(): String = values.toString()

    override fun hashCode(): Int = values.hashCode()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TableRow) return false
        return values == other.values
    }
}
