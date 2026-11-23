package com.runora.app.domain

import com.runora.app.model.FieldError
import com.runora.app.model.RepoResult
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightParserTest {
    @Test
    fun boundariesAndFormats() {
        mapOf(
            null to null, "" to null, " \t " to null, "0" to 0, "0.00" to 0,
            "25,5" to 2_550, "25,50" to 2_550, " 25.50 " to 2_550,
            "999,99" to 99_999, "999.99" to 99_999,
        ).forEach { (input, expected) ->
            assertEquals(input.orEmpty(), RepoResult.Success(expected), WeightParser.parse(input))
        }
        listOf("1000", "-0,01", "-1", "9223372036854775808").forEach {
            assertEquals(it, validationFailure("weight", FieldError.OUT_OF_RANGE), WeightParser.parse(it))
        }
        listOf("999,999", "25.500", "abc", "NaN", "Infinity", "1e2", "1 000", "1,000.00", "2,").forEach {
            assertEquals(it, validationFailure("weight", FieldError.INVALID_FORMAT), WeightParser.parse(it))
        }
    }
}
