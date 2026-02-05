package com.example.wallet.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(statements = {
        "DELETE FROM wallet",
        "INSERT INTO wallet(id, balance) VALUES ('11111111-1111-1111-1111-111111111111', 1000.00)"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private WalletOperationRequest depositRequest;

    @BeforeEach
    void setUp() {
        depositRequest = new WalletOperationRequest(
                java.util.UUID.fromString("11111111-1111-1111-1111-111111111111"),
                com.example.wallet.domain.OperationType.DEPOSIT,
                new java.math.BigDecimal("250.00")
        );
    }

    @Test
    void shouldDepositToWallet() throws Exception {
        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value("11111111-1111-1111-1111-111111111111"))
                .andExpect(jsonPath("$.balance").value(1250.00));
    }

    @Test
    void shouldReturnConflictOnInsufficientFunds() throws Exception {
        String payload = """
                {
                  "walletId": "11111111-1111-1111-1111-111111111111",
                  "operationType": "WITHDRAW",
                  "amount": 1200
                }
                """;

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_FUNDS"));
    }

    @Test
    void shouldReturnNotFoundForUnknownWallet() throws Exception {
        String payload = """
                {
                  "walletId": "22222222-2222-2222-2222-222222222222",
                  "operationType": "DEPOSIT",
                  "amount": 100
                }
                """;

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("WALLET_NOT_FOUND"));
    }

    @Test
    void shouldReturnBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"));
    }

    @Test
    void shouldGetWalletBalance() throws Exception {
        mockMvc.perform(get("/api/v1/wallets/{walletId}", "11111111-1111-1111-1111-111111111111"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value("11111111-1111-1111-1111-111111111111"))
                .andExpect(jsonPath("$.balance").value(1000.00));
    }
}
