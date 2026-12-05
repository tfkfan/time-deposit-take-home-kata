package org.ikigaidigital.errors

import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.BindException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(ex: BusinessException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(ex.status).body(
            ErrorResponse(
                code = ex.code,
                message = ex.message ?: ex.errorCode.message,
                fieldErrors = ex.fieldErrors.ifEmpty { null }
            )
        )

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException): ResponseEntity<ErrorResponse> {
        val field = ex.name ?: "value"
        return badRequest(ErrorCode.INVALID_PARAMETER, ErrorCode.INVALID_PARAMETER.message.replace("{field}", field))
    }

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingParameter(ex: MissingServletRequestParameterException): ResponseEntity<ErrorResponse> =
        badRequest(ErrorCode.MISSING_PARAMETER, ErrorCode.MISSING_PARAMETER.message.replace("{field}", ex.parameterName))

    @ExceptionHandler(MissingRequestHeaderException::class)
    fun handleMissingHeader(ex: MissingRequestHeaderException): ResponseEntity<ErrorResponse> =
        badRequest(ErrorCode.MISSING_HEADER, ErrorCode.MISSING_HEADER.message.replace("{field}", ex.headerName))

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(ex: ConstraintViolationException): ResponseEntity<ErrorResponse> {
        val fieldErrors = ex.constraintViolations.map {
            FieldError(field = it.propertyPath.toString(), message = it.message)
        }
        return badRequest(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.message, fieldErrors.ifEmpty { null })
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> =
        validationErrorResponse(ex.bindingResult.fieldErrors)

    @ExceptionHandler(BindException::class)
    fun handleBind(ex: BindException): ResponseEntity<ErrorResponse> =
        validationErrorResponse(ex.fieldErrors)

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleNotReadable(ex: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> =
        badRequest(ErrorCode.MALFORMED_BODY, ErrorCode.MALFORMED_BODY.message)

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrity(ex: DataIntegrityViolationException): ResponseEntity<ErrorResponse> {
        val code = DatabaseErrorMapper.toErrorCode(ex)
        return ResponseEntity.status(code.status).body(ErrorResponse(code = code.code, message = code.message))
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception): ResponseEntity<ErrorResponse> {
        log.error("Unexpected error handling request", ex)
        val code = ErrorCode.INTERNAL_ERROR
        return ResponseEntity.status(code.status).body(ErrorResponse(code = code.code, message = code.message))
    }

    private fun validationErrorResponse(
        fieldErrors: List<org.springframework.validation.FieldError>
    ): ResponseEntity<ErrorResponse> {
        val mapped = fieldErrors.map {
            FieldError(field = it.field, message = it.defaultMessage ?: "Invalid value")
        }
        return badRequest(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.message, mapped.ifEmpty { null })
    }

    private fun badRequest(
        code: ErrorCode,
        message: String,
        fieldErrors: List<FieldError>? = null
    ): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(code = code.code, message = message, fieldErrors = fieldErrors)
        )
}
