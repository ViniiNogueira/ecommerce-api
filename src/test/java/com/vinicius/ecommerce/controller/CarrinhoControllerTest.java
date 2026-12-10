package com.vinicius.ecommerce.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vinicius.ecommerce.exception.GlobalExceptionHandler;
import com.vinicius.ecommerce.service.CarrinhoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CarrinhoControllerTest {
    @Mock private CarrinhoService carrinhoService;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CarrinhoController(carrinhoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void patchSemCamposRetorna400() throws Exception {
        mockMvc.perform(patch("/carrinhos/1/itens/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(carrinhoService);
    }
}
