package com.example.apiconsultacredito.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = KafkaTopicConfig.class)
@TestPropertySource(properties = {
    "spring.kafka.bootstrap-servers=localhost:9092"
})
class KafkaTopicConfigTest {

    private KafkaTopicConfig kafkaTopicConfig;

    @BeforeEach
    void setUp() {
        kafkaTopicConfig = new KafkaTopicConfig();
    }

    @Test
    void consultaEventoTopic_DeveRetornarTopicoConfiguradoCorretamente() {
        NewTopic topic = kafkaTopicConfig.consultaEventoTopic();

        assertNotNull(topic, "Tópico não deve ser nulo");
        assertEquals("consulta-evento", topic.name(), "Nome do tópico deve ser 'consulta-evento'");
        assertEquals(3, topic.numPartitions(), "Número de partições deve ser 3");
        assertEquals((short) 1, topic.replicationFactor(), "Fator de replicação deve ser 1");
    }

    @Test
    void auditoriaTopic_DeveRetornarTopicoConfiguradoCorretamente() {
        NewTopic topic = kafkaTopicConfig.auditoriaTopic();

        assertNotNull(topic, "Tópico não deve ser nulo");
        assertEquals("auditoria", topic.name(), "Nome do tópico deve ser 'auditoria'");
        assertEquals(3, topic.numPartitions(), "Número de partições deve ser 3");
        assertEquals((short) 1, topic.replicationFactor(), "Fator de replicação deve ser 1");
    }

    @Test
    void healthCheckTopic_DeveRetornarTopicoConfiguradoCorretamente() {
        NewTopic topic = kafkaTopicConfig.healthCheckTopic();

        assertNotNull(topic, "Tópico não deve ser nulo");
        assertEquals("health-check", topic.name(), "Nome do tópico deve ser 'health-check'");
        assertEquals(1, topic.numPartitions(), "Número de partições deve ser 1");
        assertEquals((short) 1, topic.replicationFactor(), "Fator de replicação deve ser 1");
    }

    @Test
    void todosOsTopicos_DevemTerConfiguracoesConsistentes() {
        NewTopic consultaEvento = kafkaTopicConfig.consultaEventoTopic();
        NewTopic auditoria = kafkaTopicConfig.auditoriaTopic();
        NewTopic healthCheck = kafkaTopicConfig.healthCheckTopic();

        assertEquals(consultaEvento.replicationFactor(), auditoria.replicationFactor(),
                "Todos os tópicos devem ter o mesmo fator de replicação");
        assertEquals(consultaEvento.replicationFactor(), healthCheck.replicationFactor(),
                "Todos os tópicos devem ter o mesmo fator de replicação");
    }

    @Test
    void todosOsTopicos_DevemTerNomesUnicos() {
        NewTopic consultaEvento = kafkaTopicConfig.consultaEventoTopic();
        NewTopic auditoria = kafkaTopicConfig.auditoriaTopic();
        NewTopic healthCheck = kafkaTopicConfig.healthCheckTopic();

        assertNotEquals(consultaEvento.name(), auditoria.name(),
                "Tópicos devem ter nomes únicos");
        assertNotEquals(consultaEvento.name(), healthCheck.name(),
                "Tópicos devem ter nomes únicos");
        assertNotEquals(auditoria.name(), healthCheck.name(),
                "Tópicos devem ter nomes únicos");
    }

    @Test
    void topicos_DevemTerNomesValidos() {
        NewTopic consultaEvento = kafkaTopicConfig.consultaEventoTopic();
        NewTopic auditoria = kafkaTopicConfig.auditoriaTopic();
        NewTopic healthCheck = kafkaTopicConfig.healthCheckTopic();

        assertTrue(consultaEvento.name().matches("^[a-zA-Z0-9._-]+$"),
                "Nome do tópico deve seguir convenções válidas");
        assertTrue(auditoria.name().matches("^[a-zA-Z0-9._-]+$"),
                "Nome do tópico deve seguir convenções válidas");
        assertTrue(healthCheck.name().matches("^[a-zA-Z0-9._-]+$"),
                "Nome do tópico deve seguir convenções válidas");
        
        assertFalse(consultaEvento.name().isEmpty(), "Nome do tópico não deve ser vazio");
        assertFalse(auditoria.name().isEmpty(), "Nome do tópico não deve ser vazio");
        assertFalse(healthCheck.name().isEmpty(), "Nome do tópico não deve ser vazio");
    }

    @Test
    void topicos_DevemTerConfiguracoesMinimas() {
        NewTopic consultaEvento = kafkaTopicConfig.consultaEventoTopic();
        NewTopic auditoria = kafkaTopicConfig.auditoriaTopic();
        NewTopic healthCheck = kafkaTopicConfig.healthCheckTopic();

        assertTrue(consultaEvento.numPartitions() >= 1,
                "Número de partições deve ser pelo menos 1");
        assertTrue(auditoria.numPartitions() >= 1,
                "Número de partições deve ser pelo menos 1");
        assertTrue(healthCheck.numPartitions() >= 1,
                "Número de partições deve ser pelo menos 1");
        
        assertTrue(consultaEvento.replicationFactor() >= 1,
                "Fator de replicação deve ser pelo menos 1");
        assertTrue(auditoria.replicationFactor() >= 1,
                "Fator de replicação deve ser pelo menos 1");
        assertTrue(healthCheck.replicationFactor() >= 1,
                "Fator de replicação deve ser pelo menos 1");
    }

    @Test
    void topicos_DevemSerCriadosIndependentemente() {
        NewTopic consultaEvento1 = kafkaTopicConfig.consultaEventoTopic();
        NewTopic consultaEvento2 = kafkaTopicConfig.consultaEventoTopic();
        
        NewTopic auditoria1 = kafkaTopicConfig.auditoriaTopic();
        NewTopic auditoria2 = kafkaTopicConfig.auditoriaTopic();
        
        NewTopic healthCheck1 = kafkaTopicConfig.healthCheckTopic();
        NewTopic healthCheck2 = kafkaTopicConfig.healthCheckTopic();

        assertNotSame(consultaEvento1, consultaEvento2,
                "Devem ser instâncias diferentes");
        assertEquals(consultaEvento1.name(), consultaEvento2.name(),
                "Mas com mesmas configurações");
        
        assertNotSame(auditoria1, auditoria2,
                "Devem ser instâncias diferentes");
        assertEquals(auditoria1.name(), auditoria2.name(),
                "Mas com mesmas configurações");
        
        assertNotSame(healthCheck1, healthCheck2,
                "Devem ser instâncias diferentes");
        assertEquals(healthCheck1.name(), healthCheck2.name(),
                "Mas com mesmas configurações");
    }

    @Test
    void configuracaoDeTopicos_DeveSerApropriada() {
        NewTopic consultaEvento = kafkaTopicConfig.consultaEventoTopic();
        NewTopic auditoria = kafkaTopicConfig.auditoriaTopic();
        NewTopic healthCheck = kafkaTopicConfig.healthCheckTopic();

        assertEquals(3, consultaEvento.numPartitions(),
                "Tópico de consulta-evento deve ter 3 partições");
        assertEquals(3, auditoria.numPartitions(),
                "Tópico de auditoria deve ter 3 partições");
        assertEquals(1, healthCheck.numPartitions(),
                "Tópico de health-check deve ter 1 partição");
        
        assertEquals((short) 1, consultaEvento.replicationFactor(),
                "Para desenvolvimento, replicação 1 é adequada");
        assertEquals((short) 1, auditoria.replicationFactor(),
                "Para desenvolvimento, replicação 1 é adequada");
        assertEquals((short) 1, healthCheck.replicationFactor(),
                "Para desenvolvimento, replicação 1 é adequada");
    }
}