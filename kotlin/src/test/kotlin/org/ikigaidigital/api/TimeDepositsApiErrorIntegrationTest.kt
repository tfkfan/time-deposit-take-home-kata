package org.ikigaidigital.api

import org.hamcrest.Matchers.containsString
import org.ikigaidigital.service.TimeDepositService
import org.ikigaidigital.support.AbstractPostgresIntegrationTest
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@AutoConfigureMockMvc
class TimeDepositsApiErrorIntegrationTest : AbstractPostgresIntegrationTest() {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var service: TimeDepositService

    @Test
    fun `malformed date returns 400 naming the parameter with no stack trace`() {
        mockMvc.perform(post("/time-deposits/update-balances").param("date", "not-a-date"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
            .andExpect(jsonPath("$.message", containsString("date")))
            .andExpect(jsonPath("$.trace").doesNotExist())
    }

    @Test
    fun `unexpected server fault is masked to internal error`() {
        Mockito.`when`(service.updateBalances(ArgumentMatchers.any(java.time.LocalDate::class.java) ?: java.time.LocalDate.now()))
            .thenThrow(RuntimeException("sensitive detail"))

        mockMvc.perform(post("/time-deposits/update-balances"))
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
            .andExpect(jsonPath("$.message").value("Internal error"))
            .andExpect(jsonPath("$.trace").doesNotExist())
    }
}
