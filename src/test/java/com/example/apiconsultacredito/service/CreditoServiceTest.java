package com.example.apiconsultacredito.service;

import com.example.apiconsultacredito.exception.CreditoNotFoundException;
import com.example.apiconsultacredito.model.Credito;
import com.example.apiconsultacredito.repository.CreditoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreditoServiceTest {

    @Mock
    private CreditoRepository creditoRepository;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @InjectMocks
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
    void buscarCreditosPorNumeroNfse_DeveRetornarListaDeCreditos_QuandoEncontrarCreditos() {
        String numeroNfse = "7891011";
        when(creditoRepository.findByNumeroNfse(numeroNfse))
                .thenReturn(creditosMock);

        List<Credito> resultado = creditoService.buscarPorNumeroNfse(numeroNfse);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("123456", resultado.get(0).getNumeroCredito());
        assertEquals("789012", resultado.get(1).getNumeroCredito());
        
        verify(creditoRepository).findByNumeroNfse(numeroNfse);
        verify(kafkaProducerService).enviarEventoSucesso(
                anyString(), eq(numeroNfse), eq("POR_NFSE"), eq(2), anyLong());
    }

    @Test
    void buscarCreditosPorNumeroNfse_DeveLancarExcecao_QuandoNaoEncontrarCreditos() {
        String numeroNfse = "9999999";
        when(creditoRepository.findByNumeroNfse(numeroNfse))
                .thenReturn(Collections.emptyList());

        CreditoNotFoundException exception = assertThrows(
                CreditoNotFoundException.class,
                () -> creditoService.buscarPorNumeroNfse(numeroNfse)
        );

        assertEquals("Nenhum crédito encontrado para a NFS-e: " + numeroNfse, exception.getMessage());
        verify(creditoRepository).findByNumeroNfse(numeroNfse);
        verify(kafkaProducerService).enviarEventoErro(
                anyString(), eq(numeroNfse), eq("POR_NFSE"), anyString(), anyLong());
    }

    @Test
    void buscarCreditosPorNumeroNfse_DeveLancarExcecao_QuandoNumeroNfseForNulo() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> creditoService.buscarPorNumeroNfse(null)
        );

        assertEquals("Número da NFS-e não pode ser nulo ou vazio", exception.getMessage());
        verify(creditoRepository, never()).findCreditosByNumeroNfseOrderByDataConstituicao(anyString());
    }

    @Test
    void buscarCreditosPorNumeroNfse_DeveLancarExcecao_QuandoNumeroNfseForVazio() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> creditoService.buscarPorNumeroNfse("   ")
        );

        assertEquals("Número da NFS-e não pode ser nulo ou vazio", exception.getMessage());
        verify(creditoRepository, never()).findCreditosByNumeroNfseOrderByDataConstituicao(anyString());
    }

    @Test
    void buscarCreditoPorNumeroCredito_DeveRetornarCredito_QuandoEncontrarCredito() {
        String numeroCredito = "123456";
        when(creditoRepository.findByNumeroCredito(numeroCredito))
                .thenReturn(Optional.of(creditoMock));

        Credito resultado = creditoService.buscarPorNumeroCredito(numeroCredito);

        assertNotNull(resultado);
        assertEquals("123456", resultado.getNumeroCredito());
        assertEquals("7891011", resultado.getNumeroNfse());
        assertEquals(new BigDecimal("1500.75"), resultado.getValorIssqn());
        
        verify(creditoRepository).findByNumeroCredito(numeroCredito);
        verify(kafkaProducerService).enviarEventoSucesso(
                anyString(), eq(numeroCredito), eq("POR_NUMERO_CREDITO"), eq(1), anyLong());
    }

    @Test
    void buscarCreditoPorNumeroCredito_DeveLancarExcecao_QuandoNaoEncontrarCredito() {
        String numeroCredito = "999999";
        when(creditoRepository.findByNumeroCredito(numeroCredito))
                .thenReturn(Optional.empty());

        CreditoNotFoundException exception = assertThrows(
                CreditoNotFoundException.class,
                () -> creditoService.buscarPorNumeroCredito(numeroCredito)
        );

        assertEquals("Crédito não encontrado com número: " + numeroCredito, exception.getMessage());
        verify(creditoRepository).findByNumeroCredito(numeroCredito);
        verify(kafkaProducerService).enviarEventoErro(
                anyString(), eq(numeroCredito), eq("POR_NUMERO_CREDITO"), anyString(), anyLong());
    }

    @Test
    void buscarCreditoPorNumeroCredito_DeveLancarExcecao_QuandoNumeroCreditoForNulo() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> creditoService.buscarPorNumeroCredito(null)
        );

        assertEquals("Número do crédito não pode ser nulo ou vazio", exception.getMessage());
        verify(creditoRepository, never()).findByNumeroCredito(anyString());
    }

    @Test
    void existeCreditoPorNumero_DeveRetornarTrue_QuandoCreditoExistir() {
        String numeroCredito = "123456";
        when(creditoRepository.existsByNumeroCredito(numeroCredito)).thenReturn(true);

        boolean resultado = creditoService.existeCreditoPorNumero(numeroCredito);

        assertTrue(resultado);
        verify(creditoRepository).existsByNumeroCredito(numeroCredito);
    }

    @Test
    void existeCreditoPorNumero_DeveRetornarFalse_QuandoCreditoNaoExistir() {
        String numeroCredito = "999999";
        when(creditoRepository.existsByNumeroCredito(numeroCredito)).thenReturn(false);

        boolean resultado = creditoService.existeCreditoPorNumero(numeroCredito);

        assertFalse(resultado);
        verify(creditoRepository).existsByNumeroCredito(numeroCredito);
    }

    @Test
    void existeCreditoPorNumero_DeveRetornarFalse_QuandoNumeroForNulo() {
        boolean resultado = creditoService.existeCreditoPorNumero(null);

        assertFalse(resultado);
        verify(creditoRepository, never()).existsByNumeroCredito(anyString());
    }

    @Test
    void buscarCreditosPorTipo_DeveRetornarListaDeCreditos_QuandoEncontrarCreditos() {
        String tipoCredito = "ISSQN";
        when(creditoRepository.findByTipoCredito(tipoCredito)).thenReturn(creditosMock);

        List<Credito> resultado = creditoService.buscarCreditosPorTipo(tipoCredito);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(creditoRepository).findByTipoCredito(tipoCredito);
    }

    @Test
    void buscarCreditosPorTipo_DeveLancarExcecao_QuandoTipoForNulo() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> creditoService.buscarCreditosPorTipo(null)
        );

        assertEquals("Tipo do crédito não pode ser nulo ou vazio", exception.getMessage());
        verify(creditoRepository, never()).findByTipoCredito(anyString());
    }

    @Test
    void buscarTodosCreditos_DeveRetornarListaDeCreditos() {
        when(creditoRepository.findAll()).thenReturn(creditosMock);

        List<Credito> resultado = creditoService.buscarTodosCreditos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(creditoRepository).findAll();
    }
}