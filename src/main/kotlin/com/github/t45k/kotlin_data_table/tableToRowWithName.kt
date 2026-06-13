package com.github.t45k.kotlin_data_table

/**
 * Converts the data-table [dsl] into a list of [TableRowWithName].
 *
 * The first line is treated as the header (column names) and the remaining
 * lines as data rows. Cells are then accessible by column name, similar to a
 * `Map`.
 *
 * ```
 * tableToRowWithName {
 *     "name"  `|` "age" `|` "gender"      // header
 *     "Bob"   `|`    27 `|` Gender.MALE
 *     "Alice" `|`    34 `|` Gender.FEMALE
 * }.map { Person(it["name"], it["age"], it["gender"]) }
 * ```
 *
 * An empty body, or a body containing only the header, yields an empty list.
 *
 * @throws IllegalArgumentException if a header cell is not a [String] or if the
 * rows do not all have the same number of columns.
 */
fun tableToRowWithName(dsl: TableDsl.() -> Unit): List<TableRowWithName> {
    val allRows = TableDsl().apply(dsl).build()
    if (allRows.isEmpty()) return emptyList()

    val header = allRows.first().values.mapIndexed { index, cell ->
        cell as? String ?: throw IllegalArgumentException(
            "Header cells must be String, but column ${index + 1} was " +
                "${cell?.let { it::class.simpleName } ?: "null"}."
        )
    }
    val dataRows = allRows.drop(1)

    requireUniformColumns(buildList<List<Any?>> {
        add(header)
        dataRows.forEach { add(it.values) }
    })

    return dataRows.map { row -> TableRowWithName(header.zip(row.values).toMap()) }
}

/**
 * A single named row of a data table, backed by a column-name to value [Map].
 *
 * Reads via [get] are unchecked casts: keeping the requested type consistent
 * with the actual cell value is the caller's responsibility.
 */
class TableRowWithName internal constructor(internal val values: Map<String, Any?>) {
    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(key: String): T {
        require(values.containsKey(key)) {
            "No column named \"$key\". Available columns: ${values.keys}."
        }
        return values[key] as T
    }

    override fun toString(): String = values.toString()

    override fun hashCode(): Int = values.hashCode()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TableRowWithName) return false
        return values == other.values
    }
}
