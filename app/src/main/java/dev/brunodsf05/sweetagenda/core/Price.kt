package dev.brunodsf05.sweetagenda.core

enum class PriceParsingError {
    NON_NUMERIC,
    HAS_MORE_THAN_TWO_DECIMALS
}

/**
 * Parses a price from a string and converts it to an integer representation in cents.
 *
 * Rules:
 * - See [PriceParsingError] for what [line] can't be.
 *
 * Return:
 * - A Pair where:
 *   - First: the parsed price in cents [Long]. If an error occurs, this will be 0.
 *   - Second: a [PriceParsingError] if parsing fails, or null if successful.
 */
fun parsePriceFromString(line: String): Pair<Long, PriceParsingError?> {
    val trimmed = line.trim()
    if (trimmed.isEmpty()) return Pair(0, null)

    val parts = trimmed.split(".", limit = 2)

    val left = parsePositiveLong(parts[0]) ?: return Pair(0, PriceParsingError.NON_NUMERIC)

    var right = 0L
    if (parts.size == 2) {
        val decimalPart = parts[1]
        if (decimalPart.length > 2) return Pair(0, PriceParsingError.HAS_MORE_THAN_TWO_DECIMALS)

        val parsed = parsePositiveLong(decimalPart) ?: return Pair(0, PriceParsingError.NON_NUMERIC)

        // If user types .1, it's 10 cents. If .01, it's 1 cent.
        right = if (decimalPart.length == 1) parsed * 10 else parsed
    }

    val cents = (left * 100L) + right
    return Pair(cents, null)
}

/**
 * Parses a price in cents to a string representation.
 */
fun parsePriceToString(cents: Long): String {
    val left = cents / 100
    val right = cents % 100

    if (right == 0L) return "$left"

    val rightStr = right.toString().padStart(2, '0')
    return "$left.$rightStr"
}

private const val char_0 = '0'.code

/**
 * Parses a positive integer from a string.
 * If the string is empty, returns 0.
 * If the string is not a positive integer, returns null.
 * If the string contains non-numeric characters, returns null.
 */
private fun parsePositiveLong(line: String): Long? {
    // Ignore spaces
    val trimmed = line.trim()

    if (trimmed == "")
        return 0

    // Parse each char to a digit
    var number = 0L

    for (c in trimmed) {
        val digit = c.code - char_0

        if (digit !in 0..9)
            return null

        number = number * 10 + digit
    }

    return number
}