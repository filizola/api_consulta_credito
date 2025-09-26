package com.example.apiconsultacredito.controller;

import com.example.apiconsultacredito.model.Credito;
import com.example.apiconsultacredito.service.CreditoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

@RestController
@RequestMapping("/api/creditos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CreditoController {

    private static final Logger logger = LoggerFactory.getLogger(CreditoController.class);

    private final CreditoService creditoService;

    public CreditoController(CreditoService creditoService) {
        this.creditoService = creditoService;
    }

    @GetMapping("/{numeroNfse}")
    public ResponseEntity<List<Credito>> buscarCreditosPorNumeroNfse(
            @PathVariable @NotBlank(message = "Número da NFS-e é obrigatório") String numeroNfse) {
        logger.info("Recebida requisição para buscar créditos por NFS-e: {}", numeroNfse);
        
        List<Credito> creditos = creditoService.buscarPorNumeroNfse(numeroNfse);
        
        logger.info("Retornando {} créditos para NFS-e: {}", creditos.size(), numeroNfse);
        return ResponseEntity.ok(creditos);
    }

    @GetMapping("/credito/{numeroCredito}")
    public ResponseEntity<Credito> buscarCreditoPorNumeroCredito(
            @PathVariable @NotBlank(message = "Número do crédito é obrigatório") String numeroCredito) {
        logger.info("Recebida requisição para buscar crédito por número: {}", numeroCredito);
        
        Credito credito = creditoService.buscarPorNumeroCredito(numeroCredito);
        
        logger.info("Retornando crédito: {}", credito.getNumeroCredito());
        return ResponseEntity.ok(credito);
    }

    @GetMapping("/tipo/{tipoCredito}")
    public ResponseEntity<List<Credito>> buscarCreditosPorTipo(
            @PathVariable @NotBlank(message = "Tipo do crédito é obrigatório") String tipoCredito) {
        logger.info("Recebida requisição para buscar créditos por tipo: {}", tipoCredito);
        
        List<Credito> creditos = creditoService.buscarCreditosPorTipo(tipoCredito);
        
        logger.info("Retornando {} créditos do tipo: {}", creditos.size(), tipoCredito);
        return ResponseEntity.ok(creditos);
    }

    @GetMapping("/existe/{numeroCredito}")
    public ResponseEntity<Boolean> verificarExistenciaCredito(
            @PathVariable @NotBlank(message = "Número do crédito é obrigatório") String numeroCredito) {
        logger.info("Verificando existência do crédito: {}", numeroCredito);
        
        boolean existe = creditoService.existeCreditoPorNumero(numeroCredito);
        
        logger.info("Crédito {} existe: {}", numeroCredito, existe);
        return ResponseEntity.ok(existe);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        logger.debug("Health check executado");
        return ResponseEntity.ok("API de Consulta de Créditos está funcionando!");
    }
}