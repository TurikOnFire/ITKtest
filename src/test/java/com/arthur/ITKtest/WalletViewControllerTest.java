package com.arthur.ITKtest;

import com.arthur.ITKtest.controller.WalletViewController;
import com.arthur.ITKtest.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.comparesEqualTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WalletViewController.class)
@AutoConfigureMockMvc
class WalletViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WalletService service;

    private UUID walletId;

    @BeforeEach
    void setUp() {
        walletId = UUID.randomUUID();
    }

    @Test
    @WithMockUser
    void shouldReturnHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    @WithMockUser
    void shouldReturnWalletsPage() throws Exception {

        when(service.getAllWallets()).thenReturn(List.of());

        mockMvc.perform(get("/wallets"))
                .andExpect(status().isOk())
                .andExpect(view().name("wallets"))
                .andExpect(model().attributeExists("wallets"));
    }

    @Test
    @WithMockUser
    void shouldReturnSingleWalletPage() throws Exception {

        when(service.getBalance(walletId))
                .thenReturn(BigDecimal.valueOf(100.00));

        mockMvc.perform(get("/wallets/" + walletId))
                .andExpect(status().isOk())
                .andExpect(view().name("wallet"))
                .andExpect(model().attribute("walletId", walletId))
                .andExpect(model().attribute("balance",
                        comparesEqualTo(BigDecimal.valueOf(100))))
                .andExpect(model().attributeExists("operation"));
    }

    @Test
    @WithMockUser
    void shouldRedirectAfterSuccessfulOperation() throws Exception {

        mockMvc.perform(post("/wallets/" + walletId)
                        .with(csrf())
                        .param("operationType", "DEPOSIT")
                        .param("amount", "50"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wallets/" + walletId));
    }

    @Test
    @WithMockUser
    void shouldAddFlashErrorWhenServiceThrowsException() throws Exception {

        doThrow(new RuntimeException("Insufficient funds"))
                .when(service)
                .operate(any());

        mockMvc.perform(post("/wallets/" + walletId)
                        .with(csrf())
                        .param("operationType", "WITHDRAW")
                        .param("amount", "500"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"))
                .andExpect(redirectedUrl("/wallets/" + walletId));
    }
}

