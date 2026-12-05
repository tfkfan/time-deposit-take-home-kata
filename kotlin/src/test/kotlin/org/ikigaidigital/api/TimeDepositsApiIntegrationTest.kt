package org.ikigaidigital.api

import org.hamcrest.Matchers.hasSize
import org.hamcrest.Matchers.nullValue
import org.ikigaidigital.support.AbstractPostgresIntegrationTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@AutoConfigureMockMvc
class TimeDepositsApiIntegrationTest : AbstractPostgresIntegrationTest() {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    @BeforeEach
    fun resetDatabase() {
        jdbcTemplate.update("DELETE FROM withdrawals")
        jdbcTemplate.update("DELETE FROM time_deposits")
        jdbcTemplate.update(
            """
            INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
            (1, 'basic', '2024-01-01', NULL, 1234567.00),
            (2, 'student', '2024-01-01', NULL, 50000.00),
            (3, 'premium', '2024-01-01', NULL, 250000.00),
            (4, 'gold', '2024-01-01', NULL, 100000.00)
            """.trimIndent()
        )
        jdbcTemplate.update(
            """
            INSERT INTO withdrawals (id, time_deposit_id, amount, date) VALUES
            (1, 2, 250.00, '2024-06-30'),
            (2, 2, 500.00, '2024-08-15')
            """.trimIndent()
        )
    }

    @Test
    fun `retrieves all deposits with shape ordering and withdrawals`() {
        mockMvc.perform(get("/time-deposits"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$", hasSize<Any>(4)))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].planType").value("basic"))
            .andExpect(jsonPath("$[0].balance").value(1234567.0))
            .andExpect(jsonPath("$[0].openedDate").value("2024-01-01"))
            .andExpect(jsonPath("$[0].lastInterestAppliedDate").value(nullValue()))
            .andExpect(jsonPath("$[0].withdrawals", hasSize<Any>(0)))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].planType").value("student"))
            .andExpect(jsonPath("$[1].balance").value(50000.0))
            .andExpect(jsonPath("$[1].withdrawals", hasSize<Any>(2)))
            .andExpect(jsonPath("$[1].withdrawals[0].amount").value(250.0))
            .andExpect(jsonPath("$[1].withdrawals[0].date").value("2024-06-30"))
            .andExpect(jsonPath("$[1].withdrawals[1].amount").value(500.0))
            .andExpect(jsonPath("$[1].withdrawals[1].date").value("2024-08-15"))
            .andExpect(jsonPath("$[2].planType").value("premium"))
            .andExpect(jsonPath("$[3].planType").value("gold"))
    }

    @Test
    fun `updates balances for an explicit date and persists`() {
        mockMvc.perform(post("/time-deposits/update-balances").param("date", "2024-02-15"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$", hasSize<Any>(4)))
            .andExpect(jsonPath("$[0].balance").value(1235595.81))
            .andExpect(jsonPath("$[0].lastInterestAppliedDate").value("2024-02-15"))
            .andExpect(jsonPath("$[1].balance").value(50125.0))
            .andExpect(jsonPath("$[1].lastInterestAppliedDate").value("2024-02-15"))
            .andExpect(jsonPath("$[2].balance").value(250000.0))
            .andExpect(jsonPath("$[2].lastInterestAppliedDate").value(nullValue()))
            .andExpect(jsonPath("$[3].balance").value(100000.0))
            .andExpect(jsonPath("$[3].lastInterestAppliedDate").value(nullValue()))

        mockMvc.perform(get("/time-deposits"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].balance").value(1235595.81))
            .andExpect(jsonPath("$[1].balance").value(50125.0))
            .andExpect(jsonPath("$[2].balance").value(250000.0))
            .andExpect(jsonPath("$[3].balance").value(100000.0))
    }

    @Test
    fun `updates balances idempotently for a repeated date`() {
        mockMvc.perform(post("/time-deposits/update-balances").param("date", "2024-02-15"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].balance").value(1235595.81))

        mockMvc.perform(post("/time-deposits/update-balances").param("date", "2024-02-15"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].balance").value(1235595.81))
            .andExpect(jsonPath("$[0].lastInterestAppliedDate").value("2024-02-15"))
            .andExpect(jsonPath("$[1].balance").value(50125.0))
            .andExpect(jsonPath("$[1].lastInterestAppliedDate").value("2024-02-15"))
            .andExpect(jsonPath("$[2].balance").value(250000.0))
            .andExpect(jsonPath("$[3].balance").value(100000.0))
    }

    @Test
    fun `updates balances defaulting to today when date is omitted`() {
        mockMvc.perform(post("/time-deposits/update-balances"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$", hasSize<Any>(4)))
            .andExpect(jsonPath("$[0].balance").value(1235595.81))
            .andExpect(jsonPath("$[0].lastInterestAppliedDate").value(java.time.LocalDate.now().toString()))
            .andExpect(jsonPath("$[1].balance").value(50000.0))
            .andExpect(jsonPath("$[1].lastInterestAppliedDate").value(nullValue()))
            .andExpect(jsonPath("$[2].balance").value(251041.67))
            .andExpect(jsonPath("$[2].lastInterestAppliedDate").value(java.time.LocalDate.now().toString()))
            .andExpect(jsonPath("$[3].balance").value(100000.0))
            .andExpect(jsonPath("$[3].lastInterestAppliedDate").value(nullValue()))
    }
}
