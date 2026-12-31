package com.example.data

enum class MinutesError {
    BLANK,
    NOT_WHOLE_NUMBER,
    OUT_OF_RANGE,
}

sealed interface MinutesValidationResult {
    data class Valid(val minutes: Int) : MinutesValidationResult
    data class Invalid(val error: MinutesError) : MinutesValidationResult
}

private val SIGNED_INTEGER_REGEX = Regex("^-?[0-9]+$")

fun validateWholeMinutes(
    rawInput: String,
    min: Int = CampusFitConstants.MIN_MINUTES,
    max: Int = CampusFitConstants.MAX_MINUTES,
): MinutesValidationResult {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) {
        return MinutesValidationResult.Invalid(MinutesError.BLANK)
    }
    if (!SIGNED_INTEGER_REGEX.matches(trimmed)) {
        return MinutesValidationResult.Invalid(MinutesError.NOT_WHOLE_NUMBER)
    }
    val parsed = trimmed.toLongOrNull()
        ?: return MinutesValidationResult.Invalid(MinutesError.OUT_OF_RANGE)
    if (parsed < min || parsed > max) {
        return MinutesValidationResult.Invalid(MinutesError.OUT_OF_RANGE)
    }
    return MinutesValidationResult.Valid(parsed.toInt())
}
