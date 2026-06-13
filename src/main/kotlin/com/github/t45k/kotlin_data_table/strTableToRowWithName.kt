package com.github.t45k.kotlin_data_table

/**
 * Parses a multi-line [table] string into a list of [StrTableRowWithName].
 *
 * The first non-blank line is treated as the header (column names) and the rest
 * as data rows. Lines are split in an OS-independent way (`\n`, `\r\n` and `\r`
 * are all accepted) and blank lines are ignored. Every cell is trimmed.
 *
 * ```
 * strTableToRowWithName(
 *     """
 *     name  | age | gender
 *     Bob   |  27 | MALE
 *     Alice |  34 | FEMALE
 *     """.trimIndent()
 * ).map { Person(it["name"], it["age"].toInt(), Gender.valueOf(it["gender"])) }
 * ```
 *
 * An empty string, or one containing only a header line, yields an empty list.
 *
 * @throws IllegalArgumentException if the rows do not all have the same number
 * of columns.
 */
fun strTableToRowWithName(table: String, delimiter: String = "|"): List<StrTableRowWithName> {
    val lines = table.lines().filter { it.isNotBlank() }
    if (lines.isEmpty()) return emptyList()

    val header = lines.first().split(delimiter).map(String::trim)
    val dataRows = lines.drop(1).map { line -> line.split(delimiter).map(String::trim) }

    requireUniformColumns(buildList<List<Any?>> {
        add(header)
        dataRows.forEach { add(it) }
    })

    return dataRows.map { StrTableRowWithName(header.zip(it).toMap()) }
}

/**
 * A single named row parsed from a string table, backed by a column-name to
 * value [Map]. All cells are [String].
 */
class StrTableRowWithName internal constructor(internal val values: Map<String, String>) {
    operator fun get(key: String): String = values[key]
        ?: throw NoSuchElementException("No column named \"$key\". Available columns: ${values.keys}.")

    override fun toString(): String = values.toString()

    override fun hashCode(): Int = values.hashCode()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StrTableRowWithName) return false
        return values == other.values
    }
}
