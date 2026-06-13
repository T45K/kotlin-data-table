package com.github.t45k.kotlin_data_table

/**
 * Parses a multi-line [table] string into a list of [StrTableRow].
 *
 * Lines are split in an OS-independent way (`\n`, `\r\n` and `\r` are all
 * accepted) and blank lines are ignored. Every cell is trimmed. Mapping each
 * cell to its appropriate type is the caller's responsibility.
 *
 * ```
 * strTableToRow(
 *     """
 *     Bob   |  27 | MALE
 *     Alice |  34 | FEMALE
 *     """.trimIndent()
 * ).map { (name, age, gender) -> Person(name, age.toInt(), Gender.valueOf(gender)) }
 * ```
 *
 * @throws IllegalArgumentException if the rows do not all have the same number
 * of columns.
 */
fun strTableToRow(table: String, delimiter: String = "|"): List<StrTableRow> {
    val cells = table.lines()
        .filter { it.isNotBlank() }
        .map { line -> line.split(delimiter).map(String::trim) }
    requireUniformColumns(cells)
    return cells.map(::StrTableRow)
}

/**
 * A single row parsed from a string table.
 *
 * Supports positional access through destructuring (`component1`..`component10`,
 * i.e. up to ten columns) or through [get]. All cells are [String].
 */
class StrTableRow internal constructor(internal val values: List<String>) {
    operator fun component1(): String = values[0]
    operator fun component2(): String = values[1]
    operator fun component3(): String = values[2]
    operator fun component4(): String = values[3]
    operator fun component5(): String = values[4]
    operator fun component6(): String = values[5]
    operator fun component7(): String = values[6]
    operator fun component8(): String = values[7]
    operator fun component9(): String = values[8]
    operator fun component10(): String = values[9]

    operator fun get(index: Int): String = values[index]

    override fun toString(): String = values.toString()

    override fun hashCode(): Int = values.hashCode()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StrTableRow) return false
        return values == other.values
    }
}
