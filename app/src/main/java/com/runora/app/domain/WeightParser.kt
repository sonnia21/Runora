package com.runora.app.domain

import com.runora.app.model.FieldError
import com.runora.app.model.RepoResult
import java.math.BigDecimal

object WeightParser {
    private val format = Regex("[+-]?[0-9]+([.,][0-9]{1,2})?")
    private val maxKg = BigDecimal.valueOf(InputValidator.MAX_WEIGHT_HUNDREDTHS_KG.toLong(), 2)

    fun parse(text: String?): RepoResult<Int?> {
        val value = text?.trim().orEmpty()
        if (value.isEmpty()) return RepoResult.Success(null)
        if (!format.matches(value)) return validationFailure("weight", FieldError.INVALID_FORMAT)

        val kg = BigDecimal(value.replace(',', '.'))
        if (kg < BigDecimal.ZERO || kg > maxKg) {
            return validationFailure("weight", FieldError.OUT_OF_RANGE)
        }
        return RepoResult.Success(kg.movePointRight(2).intValueExact())
    }
}
