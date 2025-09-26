package com.example.apiconsultacredito.controller;

import com.example.apiconsultacredito.dto.ConsultaEventoDto;
import com.example.apiconsultacredito.service.KafkaProducerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(KafkaController.class)
class KafkaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void demonstrarKafka_DeveRetornarSucessoComParametroPadrao() throws Exception {
        // Given
        doNothing().when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        doNothing().when(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("sucesso"))
                .andExpect(jsonPath("$.mensagem").value("Mensagens enviadas para o Kafka com sucesso!"))
                .andExpect(jsonPath("$.evento").exists())
                .andExpect(jsonPath("$.evento.parametro").value("123456"))
                .andExpect(jsonPath("$.evento.tipoConsulta").value("NUMERO_CREDITO"))
                .andExpect(jsonPath("$.evento.endpoint").value("/api/creditos/credito/123456"))
                .andExpect(jsonPath("$.evento.timestamp").exists())
                .andExpect(jsonPath("$.evento.resultadosEncontrados").value(1))
                .andExpect(jsonPath("$.evento.tempoExecucao").value(150))
                .andExpect(jsonPath("$.topicos").isArray())
                .andExpect(jsonPath("$.topicos", hasSize(2)))
                .andExpect(jsonPath("$.topicos", hasItem("credito-consultas")))
                .andExpect(jsonPath("$.topicos", hasItem("health-check")))
                .andExpect(jsonPath("$.instrucoes").exists())
                .andExpect(jsonPath("$.instrucoes.terminal").exists())
                .andExpect(jsonPath("$.instrucoes.consumer").exists())
                .andExpect(jsonPath("$.instrucoes.visualizacao").exists());

        // Verify interactions
        verify(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        verify(kafkaProducerService).enviarMensagemSimples(eq("health-check"), eq("api-consulta-credito"), anyString());
    }

    @Test
    void demonstrarKafka_DeveRetornarSucessoComParametroCustomizado() throws Exception {
        // Given
        String numeroCredito = "789012";
        doNothing().when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        doNothing().when(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .param("numeroCredito", numeroCredito)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("sucesso"))
                .andExpect(jsonPath("$.evento.parametro").value(numeroCredito))
                .andExpect(jsonPath("$.evento.endpoint").value("/api/creditos/credito/" + numeroCredito));

        // Verify interactions
        verify(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        verify(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());
    }

    @Test
    void demonstrarKafka_DeveRetornarErroQuandoKafkaProducerFalhar() throws Exception {
        // Given
        doThrow(new RuntimeException("Erro de conexão com Kafka"))
                .when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("erro"))
                .andExpect(jsonPath("$.mensagem").value(containsString("Erro ao enviar mensagens para o Kafka")))
                .andExpect(jsonPath("$.mensagem").value(containsString("Erro de conexão com Kafka")));

        // Verify interactions
        verify(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        verify(kafkaProducerService, never()).enviarMensagemSimples(anyString(), anyString(), anyString());
    }

    @Test
    void demonstrarKafka_DeveRetornarErroQuandoEnviarMensagemSimplesFalhar() throws Exception {
        // Given
        doNothing().when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        doThrow(new RuntimeException("Erro ao enviar mensagem simples"))
                .when(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("erro"))
                .andExpect(jsonPath("$.mensagem").value(containsString("Erro ao enviar mensagens para o Kafka")))
                .andExpect(jsonPath("$.mensagem").value(containsString("Erro ao enviar mensagem simples")));

        // Verify interactions
        verify(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        verify(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());
    }

    @Test
    void demonstrarKafka_DeveValidarCorsHeaders() throws Exception {
        // Given
        doNothing().when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        doNothing().when(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .header("Origin", "http://localhost:4200")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
    }

    @Test
    void demonstrarKafka_DeveValidarEstruturaDaResposta() throws Exception {
        // Given
        doNothing().when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        doNothing().when(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").exists())
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.evento").exists())
                .andExpect(jsonPath("$.topicos").exists())
                .andExpect(jsonPath("$.instrucoes").exists())
                .andExpect(jsonPath("$.instrucoes.terminal").exists())
                .andExpect(jsonPath("$.instrucoes.consumer").exists())
                .andExpect(jsonPath("$.instrucoes.visualizacao").exists());
    }

    @Test
    void demonstrarKafka_DeveValidarTiposDoEvento() throws Exception {
        // Given
        doNothing().when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        doNothing().when(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.evento.parametro").isString())
                .andExpect(jsonPath("$.evento.tipoConsulta").isString())
                .andExpect(jsonPath("$.evento.endpoint").isString())
                .andExpect(jsonPath("$.evento.timestamp").isString())
                .andExpect(jsonPath("$.evento.resultadosEncontrados").isNumber())
                .andExpect(jsonPath("$.evento.tempoExecucao").isNumber());
    }

    @Test
    void demonstrarKafka_DeveValidarValoresDoEvento() throws Exception {
        // Given
        String numeroCredito = "555666";
        doNothing().when(kafkaProducerService).enviarEventoConsulta(any(ConsultaEventoDto.class));
        doNothing().when(kafkaProducerService).enviarMensagemSimples(anyString(), anyString(), anyString());

        // When & Then
        mockMvc.perform(post("/api/kafka/demo")
                .param("numeroCredito", numeroCredito)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.evento.parametro").value(numeroCredito))
                .andExpect(jsonPath("$.evento.tipoConsulta").value("NUMERO_CREDITO"))
                .andExpect(jsonPath("$.evento.endpoint").value("/api/creditos/credito/" + numeroCredito))
                .andExpect(jsonPath("$.evento.resultadosEncontrados").value(1))
                .andExpect(jsonPath("$.evento.tempoExecucao").value(150));
    }
}