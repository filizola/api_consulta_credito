package com.example.apiconsultacredito.controller;

import com.example.apiconsultacredito.dto.ConsultaEventoDto;
import com.example.apiconsultacredito.service.KafkaProducerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/kafka")
@CrossOrigin(origins = "*")
public class KafkaController {

    private static final Logger logger = LoggerFactory.getLogger(KafkaController.class);

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @PostMapping("/demo")
    public ResponseEntity<Map<String, Object>> demonstrarKafka(@RequestParam(defaultValue = "123456") String numeroCredito) {
        try {
            logger.info("DEMO KAFKA - Iniciando demonstração...");
            
            ConsultaEventoDto evento = new ConsultaEventoDto();
            evento.setParametro(numeroCredito);
            evento.setTipoConsulta("NUMERO_CREDITO");
            evento.setEndpoint("/api/creditos/credito/" + numeroCredito);
            evento.setTimestamp(LocalDateTime.now());
            evento.setResultadosEncontrados(1);
            evento.setTempoExecucao(150L);
            
            kafkaProducerService.enviarEventoConsulta(evento);
            
            kafkaProducerService.enviarMensagemSimples("health-check", "api-consulta-credito",
                "{\"status\":\"UP\",\"timestamp\":\"" + System.currentTimeMillis() + "\",\"service\":\"api-consulta-credito\"}");
            
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("status", "sucesso");
            resposta.put("mensagem", "Mensagens enviadas para o Kafka com sucesso!");
            resposta.put("evento", evento);
            resposta.put("topicos", new String[]{"credito-consultas", "health-check"});
            resposta.put("instrucoes", Map.of(
                "terminal", "Verifique o terminal 6 para ver as mensagens chegando em tempo real",
                "consumer", "O consumer está escutando o tópico 'credito-consultas'",
                "visualizacao", "As mensagens aparecerão no console do Kafka"
            ));
            
            logger.info("DEMO KAFKA - Mensagens enviadas com sucesso!");
            
            return ResponseEntity.ok(resposta);
            
        } catch (Exception e) {
            logger.error("Erro na demonstração do Kafka: {}", e.getMessage(), e);
            
            Map<String, Object> erro = new HashMap<>();
            erro.put("status", "erro");
            erro.put("mensagem", "Erro ao enviar mensagens para o Kafka: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(erro);
        }
    }

    @PostMapping("/erro")
    public ResponseEntity<Map<String, Object>> demonstrarErro(@RequestParam(defaultValue = "Erro de demonstração") String mensagem,
                                                              @RequestParam(defaultValue = "123456") String numeroCredito) {
        try {
            logger.info("DEMO KAFKA - Enviando evento de erro...");
            
            kafkaProducerService.enviarEventoErro("/api/kafka/erro", numeroCredito, "DEMO_ERRO", mensagem, 100L);
            
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("status", "sucesso");
            resposta.put("mensagem", "Evento de erro enviado para o Kafka!");
            resposta.put("topico", "credito-errors");
            resposta.put("erro", mensagem);
            resposta.put("numeroCredito", numeroCredito);
            
            return ResponseEntity.ok(resposta);
            
        } catch (Exception e) {
            logger.error("Erro ao enviar evento de erro: {}", e.getMessage(), e);
            
            Map<String, Object> erro = new HashMap<>();
            erro.put("status", "erro");
            erro.put("mensagem", "Erro ao enviar evento de erro: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(erro);
        }
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> obterInfoKafka() {
        Map<String, Object> info = new HashMap<>();
        
        info.put("kafka", Map.of(
            "servidor", "localhost:9092",
            "status", "Conectado",
            "topicos", Map.of(
                "credito-consultas", "Eventos de consulta de crédito",
                "credito-errors", "Eventos de erro",
                "health-check", "Verificações de saúde"
            )
        ));
        
        info.put("demonstracao", Map.of(
            "como_usar", "POST /api/kafka/demo para enviar mensagens",
            "visualizar", "Terminal 6 mostra as mensagens em tempo real",
            "conceito", "Kafka é um sistema de mensageria distribuído"
        ));
        
        info.put("fluxo", new String[]{
            "1. API recebe requisição",
            "2. Processa dados",
            "3. Envia evento para Kafka",
            "4. Consumer recebe e processa",
            "5. Logs mostram o fluxo completo"
        });
        
        return ResponseEntity.ok(info);
    }
}