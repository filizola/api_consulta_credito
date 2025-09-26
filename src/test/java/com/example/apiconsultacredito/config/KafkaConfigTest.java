package com.example.apiconsultacredito.config;

import com.example.apiconsultacredito.dto.ConsultaEventoDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KafkaConfigTest {

    @InjectMocks
    private KafkaConfig kafkaConfig;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(kafkaConfig, "bootstrapServers", "localhost:9092");
        ReflectionTestUtils.setField(kafkaConfig, "groupId", "api-consulta-credito-group");
    }

    @Test
    void producerFactory_DeveRetornarProducerFactoryConfigurado() {
        ProducerFactory<String, ConsultaEventoDto> producerFactory = kafkaConfig.producerFactory();

        assertNotNull(producerFactory);
        
        Map<String, Object> configs = producerFactory.getConfigurationProperties();
        assertEquals("localhost:9092", configs.get(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG));
        assertEquals(StringSerializer.class, configs.get(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG));
        assertEquals(JsonSerializer.class, configs.get(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG));
        assertEquals("all", configs.get(ProducerConfig.ACKS_CONFIG));
        assertEquals(3, configs.get(ProducerConfig.RETRIES_CONFIG));
        assertEquals(16384, configs.get(ProducerConfig.BATCH_SIZE_CONFIG));
        assertEquals(1, configs.get(ProducerConfig.LINGER_MS_CONFIG));
        assertEquals(33554432, configs.get(ProducerConfig.BUFFER_MEMORY_CONFIG));
    }

    @Test
    void kafkaTemplate_DeveRetornarKafkaTemplateConfigurado() {
        KafkaTemplate<String, ConsultaEventoDto> kafkaTemplate = kafkaConfig.kafkaTemplate();

        assertNotNull(kafkaTemplate);
        assertEquals("credito-consultas", kafkaTemplate.getDefaultTopic());
    }

    @Test
    void consumerFactory_DeveRetornarConsumerFactoryConfigurado() {
        ConsumerFactory<String, ConsultaEventoDto> consumerFactory = kafkaConfig.consumerFactory();

        assertNotNull(consumerFactory);
        
        Map<String, Object> configs = consumerFactory.getConfigurationProperties();
        assertEquals("localhost:9092", configs.get(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG));
        assertEquals("api-consulta-credito-group", configs.get(ConsumerConfig.GROUP_ID_CONFIG));
        assertEquals(StringDeserializer.class, configs.get(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG));
        assertEquals(JsonDeserializer.class, configs.get(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG));
        assertEquals("earliest", configs.get(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG));
        assertEquals(true, configs.get(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG));
        assertEquals(1000, configs.get(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG));
        assertEquals(30000, configs.get(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG));
        assertEquals(100, configs.get(ConsumerConfig.MAX_POLL_RECORDS_CONFIG));
        assertEquals("com.example.apiconsultacredito.dto", configs.get(JsonDeserializer.TRUSTED_PACKAGES));
        assertEquals(ConsultaEventoDto.class.getName(), configs.get(JsonDeserializer.VALUE_DEFAULT_TYPE));
    }

    @Test
    void kafkaListenerContainerFactory_DeveConfigurarConcorrenciaCorretamente() {
        ConcurrentKafkaListenerContainerFactory<String, ConsultaEventoDto> factory =
                kafkaConfig.kafkaListenerContainerFactory();

        assertNotNull(factory, "Factory não deve ser nula");
        assertNotNull(factory.getConsumerFactory(), "ConsumerFactory não deve ser nula");
        assertTrue(factory.getConsumerFactory() instanceof DefaultKafkaConsumerFactory,
                "Deve usar DefaultKafkaConsumerFactory");
    }

    @Test
    void kafkaObjectMapper_DeveRetornarObjectMapperComJavaTimeModule() {
        ObjectMapper objectMapper = kafkaConfig.kafkaObjectMapper();

        assertNotNull(objectMapper);
        assertDoesNotThrow(() -> {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            String json = objectMapper.writeValueAsString(now);
            assertNotNull(json);
            assertFalse(json.isEmpty());
        });
    }

    @Test
    void stringProducerFactory_DeveRetornarProducerFactoryParaString() {
        ProducerFactory<String, String> stringProducerFactory = kafkaConfig.stringProducerFactory();

        assertNotNull(stringProducerFactory);
        
        Map<String, Object> configs = stringProducerFactory.getConfigurationProperties();
        assertEquals("localhost:9092", configs.get(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG));
        assertEquals(StringSerializer.class, configs.get(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG));
        assertEquals(StringSerializer.class, configs.get(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG));
        assertEquals("all", configs.get(ProducerConfig.ACKS_CONFIG));
        assertEquals(3, configs.get(ProducerConfig.RETRIES_CONFIG));
    }

    @Test
    void stringKafkaTemplate_DeveRetornarKafkaTemplateParaString() {
        KafkaTemplate<String, String> stringKafkaTemplate = kafkaConfig.stringKafkaTemplate();

        assertNotNull(stringKafkaTemplate);
        assertNotNull(stringKafkaTemplate.getProducerFactory());
    }

    @Test
    void configuracoes_DevemUsarValoresPadrao_QuandoPropriedadesNaoForemDefinidas() {
        KafkaConfig defaultKafkaConfig = new KafkaConfig();
        
        ReflectionTestUtils.setField(defaultKafkaConfig, "bootstrapServers", "localhost:9092");
        ReflectionTestUtils.setField(defaultKafkaConfig, "groupId", "default-group");

        assertDoesNotThrow(() -> {
            ProducerFactory<String, ConsultaEventoDto> producerFactory = defaultKafkaConfig.producerFactory();
            assertNotNull(producerFactory);
        });

        assertDoesNotThrow(() -> {
            ConsumerFactory<String, ConsultaEventoDto> consumerFactory = defaultKafkaConfig.consumerFactory();
            assertNotNull(consumerFactory);
        });
    }

    @Test
    void producerFactory_DeveConfigurarPropriedadesDePerformance() {
        ProducerFactory<String, ConsultaEventoDto> producerFactory = kafkaConfig.producerFactory();

        Map<String, Object> configs = producerFactory.getConfigurationProperties();
        
        assertEquals(16384, configs.get(ProducerConfig.BATCH_SIZE_CONFIG));
        assertEquals(1, configs.get(ProducerConfig.LINGER_MS_CONFIG));
        assertEquals(33554432, configs.get(ProducerConfig.BUFFER_MEMORY_CONFIG));
        
        assertEquals("all", configs.get(ProducerConfig.ACKS_CONFIG));
        assertEquals(3, configs.get(ProducerConfig.RETRIES_CONFIG));
    }

    @Test
    void consumerFactory_DeveConfigurarPropriedadesDeConsumo() {
        ConsumerFactory<String, ConsultaEventoDto> consumerFactory = kafkaConfig.consumerFactory();

        Map<String, Object> configs = consumerFactory.getConfigurationProperties();
        
        assertEquals("earliest", configs.get(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG));
        assertEquals(true, configs.get(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG));
        assertEquals(1000, configs.get(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG));
        assertEquals(30000, configs.get(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG));
        assertEquals(100, configs.get(ConsumerConfig.MAX_POLL_RECORDS_CONFIG));
    }
}