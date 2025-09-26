package com.example.apiconsultacredito.controller;

import com.example.apiconsultacredito.exception.CreditoNotFoundException;
import com.example.apiconsultacredito.model.Credito;
import com.example.apiconsultacredito.service.CreditoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CreditoController.class)
class CreditoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CreditoService creditoService;

    private Credito creditoMock;
    private List<Credito> creditosMock;

    @BeforeEach
    void setUp() {
        creditoMock = new Credito(
                "123456",
                "7891011",
                LocalDate.of(2024, 2, 25),
                new BigDecimal("1500.75"),
                "ISSQN",
                true,
                new BigDecimal("5.0"),
                new BigDecimal("30000.00"),
                new BigDecimal("5000.00"),
                new BigDecimal("25000.00")
        );
        creditoMock.setId(1L);

        Credito credito2 = new Credito(
                "789012",
                "7891011",
                LocalDate.of(2024, 2, 26),
                new BigDecimal("1200.50"),
                "ISSQN",
                false,
                new BigDecimal("4.5"),
                new BigDecimal("25000.00"),
                new BigDecimal("4000.00"),
                new BigDecimal("21000.00")
        );
        credito2.setId(2L);

        creditosMock = Arrays.asList(creditoMock, credito2);
    }

    @Test
    void buscarCreditosPorNfse_RetornaListaDeCreditos() throws Exception {
        String numeroNfse = "7891011";
        when(creditoService.buscarPorNumeroNfse(numeroNfse)).thenReturn(creditosMock);

        mockMvc.perform(get("/api/creditos/{numeroNfse}", numeroNfse)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].numeroCredito", is("123456")))
                .andExpect(jsonPath("$[0].numeroNfse", is("7891011")))
                .andExpect(jsonPath("$[0].dataConstituicao", is("2024-02-25")))
                .andExpect(jsonPath("$[0].valorIssqn", is(1500.75)))
                .andExpect(jsonPath("$[0].tipoCredito", is("ISSQN")))
                .andExpect(jsonPath("$[0].simplesNacional", is("Sim")))
                .andExpect(jsonPath("$[0].aliquota", is(5.0)))
                .andExpect(jsonPath("$[0].valorFaturado", is(30000.00)))
                .andExpect(jsonPath("$[0].valorDeducao", is(5000.00)))
                .andExpect(jsonPath("$[0].baseCalculo", is(25000.00)))
                .andExpect(jsonPath("$[1].numeroCredito", is("789012")))
                .andExpect(jsonPath("$[1].simplesNacional", is("Não")));
    }

    @Test
    void buscarCreditosPorNfse_RetornaNotFound() throws Exception {
        String numeroNfse = "9999999";
        when(creditoService.buscarPorNumeroNfse(numeroNfse))
                .thenThrow(new CreditoNotFoundException("Nenhum crédito encontrado para a NFS-e: " + numeroNfse));

        mockMvc.perform(get("/api/creditos/{numeroNfse}", numeroNfse)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Nenhum crédito encontrado para a NFS-e")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void buscarCreditoPorNumeroCredito_RetornaCredito() throws Exception {
        String numeroCredito = "123456";
        when(creditoService.buscarPorNumeroCredito(numeroCredito)).thenReturn(creditoMock);

        mockMvc.perform(get("/api/creditos/credito/{numeroCredito}", numeroCredito)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.numeroCredito", is("123456")))
                .andExpect(jsonPath("$.numeroNfse", is("7891011")))
                .andExpect(jsonPath("$.dataConstituicao", is("2024-02-25")))
                .andExpect(jsonPath("$.valorIssqn", is(1500.75)))
                .andExpect(jsonPath("$.tipoCredito", is("ISSQN")))
                .andExpect(jsonPath("$.simplesNacional", is("Sim")))
                .andExpect(jsonPath("$.aliquota", is(5.0)))
                .andExpect(jsonPath("$.valorFaturado", is(30000.00)))
                .andExpect(jsonPath("$.valorDeducao", is(5000.00)))
                .andExpect(jsonPath("$.baseCalculo", is(25000.00)));
    }

    @Test
    void buscarCreditoPorNumeroCredito_RetornaNotFound() throws Exception {
        String numeroCredito = "999999";
        when(creditoService.buscarPorNumeroCredito(numeroCredito))
                .thenThrow(new CreditoNotFoundException("Crédito não encontrado para o número: " + numeroCredito));

        mockMvc.perform(get("/api/creditos/credito/{numeroCredito}", numeroCredito)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Crédito não encontrado para o número")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void buscarCreditosPorTipo_RetornaListaDeCreditos() throws Exception {
        String tipoCredito = "ISSQN";
        when(creditoService.buscarCreditosPorTipo(tipoCredito)).thenReturn(creditosMock);

        mockMvc.perform(get("/api/creditos/tipo/{tipoCredito}", tipoCredito)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].tipoCredito", is("ISSQN")))
                .andExpect(jsonPath("$[1].tipoCredito", is("ISSQN")));
    }

    @Test
    void verificarExistenciaCredito_DeveRetornarTrue() throws Exception {
        String numeroCredito = "123456";
        when(creditoService.existeCreditoPorNumero(numeroCredito)).thenReturn(true);

        mockMvc.perform(get("/api/creditos/existe/{numeroCredito}", numeroCredito)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));
    }

    @Test
    void verificarExistenciaCredito_DeveRetornarFalse() throws Exception {
        String numeroCredito = "999999";
        when(creditoService.existeCreditoPorNumero(numeroCredito)).thenReturn(false);

        mockMvc.perform(get("/api/creditos/existe/{numeroCredito}", numeroCredito)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("false"));
    }

    @Test
    void healthCheck_DeveRetornarStatusOk() throws Exception {
        mockMvc.perform(get("/api/creditos/health")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("API de Consulta de Créditos está funcionando!"));
    }

    @Test
    void buscarCreditosPorNfse_RetornaBadRequest() throws Exception {
        String numeroNfse = "7891011";
        when(creditoService.buscarPorNumeroNfse(anyString()))
                .thenThrow(new IllegalArgumentException("Número da NFS-e não pode ser nulo ou vazio"));

        mockMvc.perform(get("/api/creditos/{numeroNfse}", numeroNfse)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("Número da NFS-e não pode ser nulo ou vazio")));
    }
}