package com.example.apiconsultacredito.dto;

import com.example.apiconsultacredito.enums.TipoConsulta;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ConsultaEventoDtoTest {

    @Test
    void criarEventoSucesso_DeveCriarEventoComDadosCorretos() {
        String endpoint = "/api/creditos/123456";
        String parametro = "123456";
        String tipoConsulta = "POR_NFSE";
        Integer resultados = 5;
        Long tempoExecucao = 150L;

        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoSucesso(
                endpoint, parametro, tipoConsulta, resultados, tempoExecucao);

        assertNotNull(evento);
        assertNotNull(evento.getTimestamp());
        assertEquals(endpoint, evento.getEndpoint());
        assertEquals(parametro, evento.getParametro());
        assertEquals(tipoConsulta, evento.getTipoConsulta());
        assertEquals(resultados, evento.getResultadosEncontrados());
        assertEquals(tempoExecucao, evento.getTempoExecucao());
        assertTrue(evento.getSucesso());
        assertNull(evento.getMensagemErro());
    }

    @Test
    void criarEventoErro_DeveCriarEventoComDadosDeErro() {
        String endpoint = "/api/creditos/999999";
        String parametro = "999999";
        String tipoConsulta = "POR_NUMERO_CREDITO";
        String mensagemErro = "Crédito não encontrado";
        Long tempoExecucao = 50L;

        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoErro(
                endpoint, parametro, tipoConsulta, mensagemErro, tempoExecucao);

        assertNotNull(evento);
        assertNotNull(evento.getTimestamp());
        assertEquals(endpoint, evento.getEndpoint());
        assertEquals(parametro, evento.getParametro());
        assertEquals(tipoConsulta, evento.getTipoConsulta());
        assertEquals(0, evento.getResultadosEncontrados());
        assertEquals(tempoExecucao, evento.getTempoExecucao());
        assertFalse(evento.getSucesso());
        assertEquals(mensagemErro, evento.getMensagemErro());
    }

    @Test
    void tipoConsultaEnum_DeveConterTodosOsTipos() {
        assertEquals("POR_NFSE", TipoConsulta.POR_NFSE.name());
        assertEquals("POR_NUMERO_CREDITO", TipoConsulta.POR_NUMERO_CREDITO.name());
        assertEquals("POR_TIPO_CREDITO", TipoConsulta.POR_TIPO_CREDITO.name());
        assertEquals("VERIFICAR_EXISTENCIA", TipoConsulta.VERIFICAR_EXISTENCIA.name());
    }

    @Test
    void construtorPadrao_DeveCriarObjetoVazio() {
        ConsultaEventoDto evento = new ConsultaEventoDto();

        assertNotNull(evento);
        assertNotNull(evento.getTimestamp());
        assertNull(evento.getEndpoint());
        assertNull(evento.getParametro());
        assertNull(evento.getTipoConsulta());
        assertNull(evento.getResultadosEncontrados());
        assertNull(evento.getTempoExecucao());
        assertTrue(evento.getSucesso());
        assertNull(evento.getMensagemErro());
    }

    @Test
    void settersEGetters_DevemFuncionarCorretamente() {
        ConsultaEventoDto evento = new ConsultaEventoDto();
        LocalDateTime timestamp = LocalDateTime.now();
        String endpoint = "/api/creditos/test";
        String parametro = "test-param";
        String tipoConsulta = "POR_NFSE";
        Integer resultados = 3;
        Long tempoExecucao = 100L;
        Boolean sucesso = true;
        String mensagemErro = null;

        evento.setTimestamp(timestamp);
        evento.setEndpoint(endpoint);
        evento.setParametro(parametro);
        evento.setTipoConsulta(tipoConsulta);
        evento.setResultadosEncontrados(resultados);
        evento.setTempoExecucao(tempoExecucao);
        evento.setSucesso(sucesso);
        evento.setMensagemErro(mensagemErro);

        assertEquals(timestamp, evento.getTimestamp());
        assertEquals(endpoint, evento.getEndpoint());
        assertEquals(parametro, evento.getParametro());
        assertEquals(tipoConsulta, evento.getTipoConsulta());
        assertEquals(resultados, evento.getResultadosEncontrados());
        assertEquals(tempoExecucao, evento.getTempoExecucao());
        assertEquals(sucesso, evento.getSucesso());
        assertEquals(mensagemErro, evento.getMensagemErro());
    }

    @Test
    void criarEventoSucesso_DeveDefinirTimestampAutomaticamente() {
        LocalDateTime antes = LocalDateTime.now();

        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoSucesso(
                "/test", "param", "TIPO", 1, 100L);

        LocalDateTime depois = LocalDateTime.now();
        assertNotNull(evento.getTimestamp());
        assertTrue(evento.getTimestamp().isAfter(antes.minusSeconds(1)));
        assertTrue(evento.getTimestamp().isBefore(depois.plusSeconds(1)));
    }

    @Test
    void criarEventoErro_DeveDefinirTimestampAutomaticamente() {
        LocalDateTime antes = LocalDateTime.now();

        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoErro(
                "/test", "param", "TIPO", "erro", 50L);

        LocalDateTime depois = LocalDateTime.now();
        assertNotNull(evento.getTimestamp());
        assertTrue(evento.getTimestamp().isAfter(antes.minusSeconds(1)));
        assertTrue(evento.getTimestamp().isBefore(depois.plusSeconds(1)));
    }

    @Test
    void criarEventoSucesso_ComParametrosNulos_DevePermitirNulos() {
        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoSucesso(
                null, null, null, null, null);

        assertNotNull(evento);
        assertNotNull(evento.getTimestamp());
        assertNull(evento.getEndpoint());
        assertNull(evento.getParametro());
        assertNull(evento.getTipoConsulta());
        assertNull(evento.getResultadosEncontrados());
        assertNull(evento.getTempoExecucao());
        assertTrue(evento.getSucesso());
        assertNull(evento.getMensagemErro());
    }

    @Test
    void criarEventoErro_ComParametrosNulos_DevePermitirNulos() {
        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoErro(
                null, null, null, null, null);

        assertNotNull(evento);
        assertNotNull(evento.getTimestamp());
        assertNull(evento.getEndpoint());
        assertNull(evento.getParametro());
        assertNull(evento.getTipoConsulta());
        assertEquals(0, evento.getResultadosEncontrados());
        assertNull(evento.getTempoExecucao());
        assertFalse(evento.getSucesso());
        assertNull(evento.getMensagemErro());
    }
}