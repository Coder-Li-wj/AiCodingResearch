package com.demo.controller;

import com.demo.dto.WalletResponse;
import com.demo.service.WalletService;
import com.demo.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WalletController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(JwtUtil.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WalletService walletService;

    @BeforeEach
    void setUp() {
        // Set up authentication with storeId=1L as credentials
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(1L, 1L, Collections.emptyList()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnWalletData() throws Exception {
        WalletResponse resp = new WalletResponse();
        resp.setWalletId(1L);
        resp.setRechargeBalance(new BigDecimal("4380.50"));
        resp.setTotalBalance(new BigDecimal("52380.50"));
        resp.setStoreBalanceTotal(new BigDecimal("48000.00"));
        resp.setNeedRechargeTotal(new BigDecimal("50880.50"));
        resp.setAccounts(Collections.emptyList());

        when(walletService.getWalletData(anyLong())).thenReturn(resp);

        mockMvc.perform(get("/api/wallet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalBalance").value(52380.50))
                .andExpect(jsonPath("$.data.accounts").isArray());
    }
}
