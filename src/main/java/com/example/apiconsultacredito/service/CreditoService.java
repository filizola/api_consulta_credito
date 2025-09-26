package com.example.apiconsultacredito.service;

import com.example.apiconsultacredito.enums.TipoConsulta;
import com.example.apiconsultacredito.exception.CreditoNotFoundException;
import com.example.apiconsultacredito.model.Credito;
import com.example.apiconsultacredito.repository.CreditoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CreditoService {

    private static final Logger logger = LoggerFactory.getLogger(CreditoService.class);

    private final CreditoRepository creditoRepository;
    private final KafkaProducerService kafkaProducerService;

    public CreditoService(CreditoRepository creditoRepository, KafkaProducerService kafkaProducerService) {
        this.creditoRepository = creditoRepository;
        this.kafkaProducerService = kafkaProducerService;
    }

    public List<Credito> buscarPorNumeroNfse(String numeroNfse) {
        logger.info("Buscando créditos por NFS-e: {}", numeroNfse);
        
        long startTime = System.currentTimeMillis();
        
        try {
            if (numeroNfse == null || numeroNfse.trim().isEmpty()) {
                throw new IllegalArgumentException("Número da NFS-e não pode ser nulo ou vazio");
            }

            List<Credito> creditos = creditoRepository.findByNumeroNfse(numeroNfse.trim());
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            if (creditos.isEmpty()) {
                kafkaProducerService.enviarEventoErro(
                    "/api/creditos/" + numeroNfse,
                    numeroNfse,
                    TipoConsulta.POR_NFSE.getValor(),
                    "Nenhum crédito encontrado",
                    executionTime
                );
                
                logger.warn("Nenhum crédito encontrado para NFS-e: {}", numeroNfse);
                throw new CreditoNotFoundException("Nenhum crédito encontrado para a NFS-e: " + numeroNfse);
            }
            
            kafkaProducerService.enviarEventoSucesso(
                "/api/creditos/" + numeroNfse,
                numeroNfse,
                TipoConsulta.POR_NFSE.getValor(),
                creditos.size(),
                executionTime
            );
            
            logger.info("Encontrados {} créditos para NFS-e: {} em {}ms", creditos.size(), numeroNfse, executionTime);
            return creditos;
            
        } catch (CreditoNotFoundException e) {
            throw e;
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            kafkaProducerService.enviarEventoErro(
                "/api/creditos/" + numeroNfse,
                numeroNfse,
                TipoConsulta.POR_NFSE.getValor(),
                e.getMessage(),
                executionTime
            );
            
            logger.error("Erro ao buscar créditos por NFS-e {}: {}", numeroNfse, e.getMessage());
            throw e;
        }
    }

    public Credito buscarPorNumeroCredito(String numeroCredito) {
        logger.info("Buscando crédito por número: {}", numeroCredito);
        
        long startTime = System.currentTimeMillis();
        
        try {
            if (numeroCredito == null || numeroCredito.trim().isEmpty()) {
                throw new IllegalArgumentException("Número do crédito não pode ser nulo ou vazio");
            }

            Optional<Credito> credito = creditoRepository.findByNumeroCredito(numeroCredito.trim());
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            if (credito.isPresent()) {
                kafkaProducerService.enviarEventoSucesso(
                    "/api/creditos/numero/" + numeroCredito,
                    numeroCredito,
                    TipoConsulta.POR_NUMERO_CREDITO.getValor(),
                    1,
                    executionTime
                );
                
                logger.info("Crédito encontrado para número: {} em {}ms", numeroCredito, executionTime);
                return credito.get();
            } else {
                kafkaProducerService.enviarEventoErro(
                    "/api/creditos/numero/" + numeroCredito,
                    numeroCredito,
                    TipoConsulta.POR_NUMERO_CREDITO.getValor(),
                    "Nenhum crédito encontrado",
                    executionTime
                );
                
                logger.warn("Crédito não encontrado para número: {}", numeroCredito);
                throw new CreditoNotFoundException("Crédito não encontrado com número: " + numeroCredito);
            }
            
        } catch (CreditoNotFoundException e) {
            throw e;
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            kafkaProducerService.enviarEventoErro(
                "/api/creditos/numero/" + numeroCredito,
                numeroCredito,
                TipoConsulta.POR_NUMERO_CREDITO.getValor(),
                e.getMessage(),
                executionTime
            );
            
            logger.error("Erro ao buscar crédito por número {}: {}", numeroCredito, e.getMessage());
            throw e;
        }
    }

    public boolean existeCreditoPorNumero(String numeroCredito) {
        if (numeroCredito == null || numeroCredito.trim().isEmpty()) {
            return false;
        }
        return creditoRepository.existsByNumeroCredito(numeroCredito.trim());
    }

    public List<Credito> buscarTodosCreditos() {
        logger.info("Buscando todos os créditos");
        return creditoRepository.findAll();
    }

    public List<Credito> buscarCreditosPorTipo(String tipoCredito) {
        logger.info("Buscando créditos por tipo: {}", tipoCredito);
        
        long startTime = System.currentTimeMillis();
        
        try {
            if (tipoCredito == null || tipoCredito.trim().isEmpty()) {
                throw new IllegalArgumentException("Tipo do crédito não pode ser nulo ou vazio");
            }

            List<Credito> creditos = creditoRepository.findByTipoCredito(tipoCredito.trim());
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            kafkaProducerService.enviarEventoSucesso(
                "/api/creditos/tipo/" + tipoCredito,
                tipoCredito,
                TipoConsulta.POR_TIPO_CREDITO.getValor(),
                creditos.size(),
                executionTime
            );
            
            logger.info("Encontrados {} créditos do tipo: {} em {}ms", creditos.size(), tipoCredito, executionTime);
            return creditos;
            
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            kafkaProducerService.enviarEventoErro(
                "/api/creditos/tipo/" + tipoCredito,
                tipoCredito,
                TipoConsulta.POR_TIPO_CREDITO.getValor(),
                e.getMessage(),
                executionTime
            );
            
            logger.error("Erro ao buscar créditos por tipo {}: {}", tipoCredito, e.getMessage());
            throw e;
        }
    }
}