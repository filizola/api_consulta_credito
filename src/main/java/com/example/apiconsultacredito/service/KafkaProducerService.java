package com.example.apiconsultacredito.service;

import com.example.apiconsultacredito.dto.ConsultaEventoDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);

    @Value("${app.kafka.topic.credito-consultas:credito-consultas}")
    private String creditoConsultasTopic;

    @Autowired
    private KafkaTemplate<String, ConsultaEventoDto> kafkaTemplate;

    @Autowired
    private KafkaTemplate<String, String> stringKafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void enviarEventoConsulta(ConsultaEventoDto evento) {
        try {
            logger.debug("Enviando evento de consulta para Kafka: {}", evento);

            ListenableFuture<SendResult<String, ConsultaEventoDto>> future = 
                kafkaTemplate.send(creditoConsultasTopic, evento.getParametro(), evento);

            future.addCallback(new ListenableFutureCallback<SendResult<String, ConsultaEventoDto>>() {
                @Override
                public void onSuccess(SendResult<String, ConsultaEventoDto> result) {
                    logger.info("Evento de consulta enviado com sucesso para o tópico '{}' com offset: {} - Parâmetro: {}, Tipo: {}", 
                               creditoConsultasTopic, 
                               result.getRecordMetadata().offset(),
                               evento.getParametro(),
                               evento.getTipoConsulta());
                }

                @Override
                 public void onFailure(Throwable exception) {
                     logger.error("Falha ao enviar evento de consulta para o tópico '{}' - Parâmetro: {}, Erro: {}", 
                                 creditoConsultasTopic, 
                                 evento.getParametro(), 
                                 exception.getMessage(), 
                                 exception);
                 }
             });

        } catch (Exception e) {
            logger.error("Erro inesperado ao enviar evento para Kafka: {}", e.getMessage(), e);
        }
    }

    public ListenableFuture<SendResult<String, ConsultaEventoDto>> enviarEventoConsultaAsync(ConsultaEventoDto evento) {
        logger.debug("Enviando evento de consulta assíncrono para Kafka: {}", evento);
        
        ListenableFuture<SendResult<String, ConsultaEventoDto>> future = 
            kafkaTemplate.send(creditoConsultasTopic, evento.getParametro(), evento);
            
        future.addCallback(new ListenableFutureCallback<SendResult<String, ConsultaEventoDto>>() {
            @Override
            public void onSuccess(SendResult<String, ConsultaEventoDto> result) {
                logger.info("Evento assíncrono enviado com sucesso - Offset: {}, Parâmetro: {}", 
                           result.getRecordMetadata().offset(), 
                           evento.getParametro());
            }

            @Override
            public void onFailure(Throwable exception) {
                logger.error("Falha no envio assíncrono - Parâmetro: {}, Erro: {}", 
                            evento.getParametro(), 
                            exception.getMessage(), 
                            exception);
            }
        });
        
        return future;
    }

    public void enviarMensagemSimples(String topico, String chave, String mensagem) {
        try {
            stringKafkaTemplate.send(topico, chave, mensagem);
            logger.info("Mensagem enviada para tópico {}: {}", topico, mensagem);
        } catch (Exception e) {
            logger.error("Erro ao enviar mensagem simples para tópico {}: {}", topico, e.getMessage());
        }
    }

    public void enviarEventoComoJson(ConsultaEventoDto evento) {
        try {
            String eventoJson = objectMapper.writeValueAsString(evento);
            stringKafkaTemplate.send(creditoConsultasTopic, evento.getParametro(), eventoJson);
            logger.info("Evento enviado como JSON para tópico {}: {}", creditoConsultasTopic, eventoJson);
        } catch (Exception e) {
            logger.error("Erro ao enviar evento como JSON: {}", e.getMessage());
        }
    }

    public void enviarEventoSucesso(String endpoint, String parametro, String tipoConsulta,
                                   Integer resultados, Long tempoExecucao) {
        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoSucesso(
            endpoint, parametro, tipoConsulta, resultados, tempoExecucao);
        enviarEventoConsulta(evento);
    }

    public void enviarEventoErro(String endpoint, String parametro, String tipoConsulta,
                                String mensagemErro, Long tempoExecucao) {
        ConsultaEventoDto evento = ConsultaEventoDto.criarEventoErro(
            endpoint, parametro, tipoConsulta, mensagemErro, tempoExecucao);
        enviarEventoConsulta(evento);
    }

    public boolean isKafkaDisponivel() {
        try {
            ListenableFuture<SendResult<String, String>> future =
                stringKafkaTemplate.send("health-check", "test", "ping");
            
            future.get(java.util.concurrent.TimeUnit.SECONDS.toMillis(5),
                      java.util.concurrent.TimeUnit.MILLISECONDS);
            
            return true;
        } catch (Exception e) {
            logger.warn("Kafka não está disponível: {}", e.getMessage());
            return false;
        }
    }

    public String obterEstatisticas() {
        return String.format("Tópico principal: %s, Template configurado: %s", 
                           creditoConsultasTopic, 
                           kafkaTemplate != null ? "Sim" : "Não");
    }
}