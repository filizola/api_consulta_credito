package com.example.apiconsultacredito.service;

import com.example.apiconsultacredito.dto.ConsultaEventoDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.concurrent.ListenableFuture;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaProducerServiceTest {

    @Mock
    private KafkaTemplate<String, ConsultaEventoDto> kafkaTemplate;

    @Mock
    private KafkaTemplate<String, String> stringKafkaTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private ListenableFuture<SendResult<String, ConsultaEventoDto>> mockFuture;

    @Mock
    private ListenableFuture<SendResult<String, String>> mockStringFuture;

    @InjectMocks
    private KafkaProducerService kafkaProducerService;

    private ConsultaEventoDto consultaEventoDto;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(kafkaProducerService, "creditoConsultasTopic", "credito-consultas");
        
        consultaEventoDto = new ConsultaEventoDto();
        consultaEventoDto.setParametro("123456");
        consultaEventoDto.setTipoConsulta("POR_NUMERO_CREDITO");
        consultaEventoDto.setEndpoint("/api/creditos/123456");
        consultaEventoDto.setTimestamp(LocalDateTime.now());
        consultaEventoDto.setResultadosEncontrados(1);
        consultaEventoDto.setTempoExecucao(150L);
        consultaEventoDto.setSucesso(true);
    }

    @Test
    void enviarEventoConsulta_DeveEnviarEventoComSucesso() {
        // Arrange
        when(kafkaTemplate.send(anyString(), anyString(), any(ConsultaEventoDto.class)))
                .thenReturn(mockFuture);

        // Act
        assertDoesNotThrow(() -> kafkaProducerService.enviarEventoConsulta(consultaEventoDto));

        // Assert
        verify(kafkaTemplate).send(eq("credito-consultas"), eq("123456"), eq(consultaEventoDto));
    }

    @Test
    void enviarEventoConsulta_DeveCapturarExcecaoELogar() {
        // Arrange
        when(kafkaTemplate.send(anyString(), anyString(), any(ConsultaEventoDto.class)))
                .thenThrow(new RuntimeException("Erro de conexão"));

        // Act & Assert
        assertDoesNotThrow(() -> kafkaProducerService.enviarEventoConsulta(consultaEventoDto));
        verify(kafkaTemplate).send(anyString(), anyString(), any(ConsultaEventoDto.class));
    }

    @Test
    void enviarEventoSucesso_DeveCriarEEnviarEventoCorretamente() {
        // Arrange
        when(kafkaTemplate.send(anyString(), anyString(), any(ConsultaEventoDto.class)))
                .thenReturn(mockFuture);

        // Act
        kafkaProducerService.enviarEventoSucesso("/api/creditos/123456", "123456", "POR_NUMERO_CREDITO", 1, 200L);

        // Assert
        verify(kafkaTemplate).send(eq("credito-consultas"), eq("123456"), any(ConsultaEventoDto.class));
    }

    @Test
    void enviarEventoErro_DeveCriarEEnviarEventoDeErroCorretamente() {
        // Arrange
        when(kafkaTemplate.send(anyString(), anyString(), any(ConsultaEventoDto.class)))
                .thenReturn(mockFuture);

        // Act
        kafkaProducerService.enviarEventoErro("/api/creditos/999999", "999999", "POR_NUMERO_CREDITO", "Crédito não encontrado", 100L);

        // Assert
        verify(kafkaTemplate).send(eq("credito-consultas"), eq("999999"), any(ConsultaEventoDto.class));
    }

    @Test
    void enviarMensagemSimples_DeveEnviarMensagemStringComSucesso() {
        // Arrange
        when(stringKafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(mockStringFuture);

        // Act
        kafkaProducerService.enviarMensagemSimples("health-check", "api-consulta-credito", "{\"status\":\"UP\"}");

        // Assert
        verify(stringKafkaTemplate).send(eq("health-check"), eq("api-consulta-credito"), eq("{\"status\":\"UP\"}"));
    }

    @Test
    void enviarMensagemSimples_DeveCapturarExcecaoQuandoFalhar() {
        // Arrange
        when(stringKafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Erro de conexão"));

        // Act & Assert
        assertDoesNotThrow(() -> kafkaProducerService.enviarMensagemSimples("health-check", "api-consulta-credito", "{\"status\":\"UP\"}"));
        verify(stringKafkaTemplate).send(anyString(), anyString(), anyString());
    }

    @Test
    void isKafkaDisponivel_DeveRetornarTrueQuandoKafkaEstiverDisponivel() throws Exception {
        // Arrange
        @SuppressWarnings("unchecked")
        SendResult<String, String> mockSendResult = mock(SendResult.class);
        when(stringKafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(mockStringFuture);
        when(mockStringFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(mockSendResult);

        // Act
        boolean resultado = kafkaProducerService.isKafkaDisponivel();

        // Assert
        assertTrue(resultado);
        verify(stringKafkaTemplate).send(eq("health-check"), eq("test"), eq("ping"));
    }

    @Test
    void isKafkaDisponivel_DeveRetornarFalseQuandoKafkaNaoEstiverDisponivel() throws Exception {
        // Arrange
        when(stringKafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(mockStringFuture);
        when(mockStringFuture.get(anyLong(), any(TimeUnit.class)))
                .thenThrow(new RuntimeException("Kafka indisponível"));

        // Act
        boolean resultado = kafkaProducerService.isKafkaDisponivel();

        // Assert
        assertFalse(resultado);
        verify(stringKafkaTemplate).send(eq("health-check"), eq("test"), eq("ping"));
    }

    @Test
    void obterEstatisticas_DeveRetornarStringComInformacoes() {
        // Act
        String estatisticas = kafkaProducerService.obterEstatisticas();

        // Assert
        assertNotNull(estatisticas);
        assertTrue(estatisticas.contains("credito-consultas"));
        assertTrue(estatisticas.contains("Sim"));
    }

    @Test
    void obterEstatisticas_DeveIndicarQuandoTemplateForNulo() {
        // Arrange
        ReflectionTestUtils.setField(kafkaProducerService, "kafkaTemplate", null);

        // Act
        String estatisticas = kafkaProducerService.obterEstatisticas();

        // Assert
        assertNotNull(estatisticas);
        assertTrue(estatisticas.contains("Não"));
    }
}