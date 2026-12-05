package org.ikigaidigital.errors

import jakarta.validation.ConstraintViolationException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.core.MethodParameter
import org.springframework.http.HttpInputMessage
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.validation.BindException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import tools.jackson.module.kotlin.jacksonMapperBuilder
import java.time.LocalDate

class GlobalExceptionHandlerTest {

    private lateinit var mockMvc: MockMvc

    @RestController
    class ThrowingController {
        @GetMapping("/business")
        fun business() {
            throw BusinessException.invalidParameter("date")
        }

        @GetMapping("/type-mismatch")
        fun typeMismatch() {
            throw MethodArgumentTypeMismatchException("not-a-date", LocalDate::class.java, "date", methodParameter(), null)
        }

        @GetMapping("/missing-parameter")
        fun missingParameter() {
            throw MissingServletRequestParameterException("date", "LocalDate")
        }

        @GetMapping("/missing-header")
        fun missingHeader() {
            throw MissingRequestHeaderException("X-Trace", methodParameter())
        }

        @GetMapping("/constraint-violation")
        fun constraintViolation() {
            throw ConstraintViolationException(emptySet())
        }

        @GetMapping("/not-valid")
        fun notValid() {
            val bindingResult = BindException(Any(), "body")
            bindingResult.addError(org.springframework.validation.FieldError("body", "planType", "must not be blank"))
            throw MethodArgumentNotValidException(methodParameter(), bindingResult)
        }

        @GetMapping("/not-readable")
        fun notReadable() {
            throw HttpMessageNotReadableException("Malformed body", httpInputMessage())
        }

        @GetMapping("/unexpected")
        fun unexpected() {
            throw RuntimeException("sensitive detail")
        }
    }

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ThrowingController())
            .setControllerAdvice(GlobalExceptionHandler())
            .setMessageConverters(JacksonJsonHttpMessageConverter(jacksonMapperBuilder().build()))
            .build()
    }

    @Test
    fun `business exception renders its code message and status`() {
        mockMvc.perform(get("/business"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
            .andExpect(jsonPath("$.message").value("Invalid value for parameter 'date'"))
    }

    @Test
    fun `type mismatch names the parameter`() {
        mockMvc.perform(get("/type-mismatch"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
            .andExpect(jsonPath("$.message").value("Invalid value for parameter 'date'"))
    }

    @Test
    fun `missing parameter names the parameter`() {
        mockMvc.perform(get("/missing-parameter"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("MISSING_PARAMETER"))
            .andExpect(jsonPath("$.message").value("Missing required parameter 'date'"))
    }

    @Test
    fun `missing header names the header`() {
        mockMvc.perform(get("/missing-header"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("MISSING_HEADER"))
            .andExpect(jsonPath("$.message").value("Missing required header 'X-Trace'"))
    }

    @Test
    fun `constraint violation reports validation error`() {
        mockMvc.perform(get("/constraint-violation"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value("Validation failed"))
    }

    @Test
    fun `method argument not valid lists field errors`() {
        mockMvc.perform(get("/not-valid"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.fieldErrors[0].field").value("planType"))
            .andExpect(jsonPath("$.fieldErrors[0].message").value("must not be blank"))
    }

    @Test
    fun `unreadable message reports malformed body`() {
        mockMvc.perform(get("/not-readable"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("MALFORMED_BODY"))
            .andExpect(jsonPath("$.message").value("Malformed request body"))
    }

    @Test
    fun `unexpected exception is masked`() {
        mockMvc.perform(get("/unexpected"))
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
            .andExpect(jsonPath("$.message").value("Internal error"))
    }
}

private class ParameterSource {
    fun withParameter(parameter: String): String = parameter
}

private fun methodParameter(): MethodParameter =
    MethodParameter.forExecutable(
        ParameterSource::class.java.getDeclaredMethod("withParameter", String::class.java),
        0
    )

private fun httpInputMessage(): HttpInputMessage = Mockito.mock(HttpInputMessage::class.java)
