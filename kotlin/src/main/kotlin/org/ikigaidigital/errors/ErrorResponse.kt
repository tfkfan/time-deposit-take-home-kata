package org.ikigaidigital.errors

import com.fasterxml.jackson.annotation.JsonInclude

data class ErrorResponse(
    val code: String,
    val message: String,
    @get:JsonInclude(JsonInclude.Include.NON_EMPTY)
    val fieldErrors: List<FieldError>? = null
)

data class FieldError(
    val field: String,
    val message: String
)
