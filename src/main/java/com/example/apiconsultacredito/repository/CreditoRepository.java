package com.example.apiconsultacredito.repository;

import com.example.apiconsultacredito.model.Credito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CreditoRepository extends JpaRepository<Credito, Long> {

    List<Credito> findByNumeroNfse(String numeroNfse);

    Optional<Credito> findByNumeroCredito(String numeroCredito);

    boolean existsByNumeroCredito(String numeroCredito);

    @Query("SELECT c FROM Credito c WHERE c.numeroNfse = :numeroNfse ORDER BY c.dataConstituicao DESC")
    List<Credito> findCreditosByNumeroNfseOrderByDataConstituicao(@Param("numeroNfse") String numeroNfse);

    List<Credito> findByTipoCredito(String tipoCredito);

    List<Credito> findBySimplesNacional(boolean simplesNacional);
}