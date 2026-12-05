package org.ikigaidigital.errors

import org.springframework.http.HttpStatus

class BusinessException(
    val errorCode: ErrorCode,
    message: String,
    val fieldErrors: List<FieldError> = emptyList(),
    cause: Throwable? = null
) : RuntimeException(message, cause) {

    val code: String get() = errorCode.code

    val status: HttpStatus get() = errorCode.status

    companion object {
        fun invalidParameter(field: String): BusinessException =
            BusinessException(
                ErrorCode.INVALID_PARAMETER,
                ErrorCode.INVALID_PARAMETER.message.replace("{field}", field)
            )

        fun missingParameter(field: String): BusinessException =
            BusinessException(
                ErrorCode.MISSING_PARAMETER,
                ErrorCode.MISSING_PARAMETER.message.replace("{field}", field)
            )

        fun missingHeader(header: String): BusinessException =
            BusinessException(
                ErrorCode.MISSING_HEADER,
                ErrorCode.MISSING_HEADER.message.replace("{field}", header)
            )

        fun validationFailed(fieldErrors: List<FieldError>): BusinessException =
            BusinessException(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.message, fieldErrors)

        fun malformedBody(): BusinessException =
            BusinessException(ErrorCode.MALFORMED_BODY, ErrorCode.MALFORMED_BODY.message)

        fun constraint(errorCode: ErrorCode): BusinessException =
            BusinessException(errorCode, errorCode.message)

        fun internal(cause: Throwable? = null): BusinessException =
            BusinessException(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.message, cause = cause)
    }
}
