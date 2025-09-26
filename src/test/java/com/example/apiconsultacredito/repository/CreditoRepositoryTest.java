package com.example.apiconsultacredito.repository;

import com.example.apiconsultacredito.model.Credito;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class CreditoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CreditoRepository creditoRepository;

    private Credito credito1;
    private Credito credito2;
    private Credito credito3;

    @BeforeEach
    void setUp() {
        credito1 = new Credito(
                "123456",
                "7891011",
                LocalDate.of(2024, 2, 25),
                new BigDecimal("1500.75"),
                "ISSQN",
                true,
                new BigDecimal("5.0"),
                new BigDecimal("30000.00"),
                new BigDecimal("5000.00"),
                new BigDecimal("25000.00")
        );

        credito2 = new Credito(
                "789012",
                "7891011",
                LocalDate.of(2024, 2, 26),
                new BigDecimal("1200.50"),
                "ISSQN",
                false,
                new BigDecimal("4.5"),
                new BigDecimal("25000.00"),
                new BigDecimal("4000.00"),
                new BigDecimal("21000.00")
        );

        credito3 = new Credito(
                "654321",
                "1122334",
                LocalDate.of(2024, 1, 15),
                new BigDecimal("800.50"),
                "Outros",
                true,
                new BigDecimal("3.5"),
                new BigDecimal("20000.00"),
                new BigDecimal("3000.00"),
                new BigDecimal("17000.00")
        );

        entityManager.persistAndFlush(credito1);
        entityManager.persistAndFlush(credito2);
        entityManager.persistAndFlush(credito3);
    }

    @Test
    void findByNumeroNfse_DeveRetornarListaDeCreditos_QuandoEncontrarCreditos() {
        List<Credito> creditos = creditoRepository.findByNumeroNfse("7891011");

        assertNotNull(creditos);
        assertEquals(2, creditos.size());
        assertTrue(creditos.stream().allMatch(c -> "7891011".equals(c.getNumeroNfse())));
    }

    @Test
    void findByNumeroNfse_DeveRetornarListaVazia_QuandoNaoEncontrarCreditos() {
        List<Credito> creditos = creditoRepository.findByNumeroNfse("9999999");

        assertNotNull(creditos);
        assertTrue(creditos.isEmpty());
    }

    @Test
    void findByNumeroCredito_DeveRetornarCredito_QuandoEncontrarCredito() {
        Optional<Credito> credito = creditoRepository.findByNumeroCredito("123456");

        assertTrue(credito.isPresent());
        assertEquals("123456", credito.get().getNumeroCredito());
        assertEquals("7891011", credito.get().getNumeroNfse());
        assertEquals(new BigDecimal("1500.75"), credito.get().getValorIssqn());
    }

    @Test
    void findByNumeroCredito_DeveRetornarEmpty_QuandoNaoEncontrarCredito() {
        Optional<Credito> credito = creditoRepository.findByNumeroCredito("999999");

        assertFalse(credito.isPresent());
    }

    @Test
    void existsByNumeroCredito_DeveRetornarTrue_QuandoCreditoExistir() {
        boolean existe = creditoRepository.existsByNumeroCredito("123456");

        assertTrue(existe);
    }

    @Test
    void existsByNumeroCredito_DeveRetornarFalse_QuandoCreditoNaoExistir() {
        boolean existe = creditoRepository.existsByNumeroCredito("999999");

        assertFalse(existe);
    }

    @Test
    void findCreditosByNumeroNfseOrderByDataConstituicao_DeveRetornarCreditosOrdenados() {
        List<Credito> creditos = creditoRepository.findCreditosByNumeroNfseOrderByDataConstituicao("7891011");

        assertNotNull(creditos);
        assertEquals(2, creditos.size());
        
        assertTrue(creditos.get(0).getDataConstituicao().isAfter(creditos.get(1).getDataConstituicao()) ||
                   creditos.get(0).getDataConstituicao().isEqual(creditos.get(1).getDataConstituicao()));
    }

    @Test
    void findByTipoCredito_DeveRetornarCreditosDoTipo_QuandoEncontrarCreditos() {
        List<Credito> creditos = creditoRepository.findByTipoCredito("ISSQN");

        assertNotNull(creditos);
        assertEquals(2, creditos.size());
        assertTrue(creditos.stream().allMatch(c -> "ISSQN".equals(c.getTipoCredito())));
    }

    @Test
    void findByTipoCredito_DeveRetornarListaVazia_QuandoNaoEncontrarCreditos() {
        List<Credito> creditos = creditoRepository.findByTipoCredito("TipoInexistente");

        assertNotNull(creditos);
        assertTrue(creditos.isEmpty());
    }

    @Test
    void findBySimplesNacional_DeveRetornarCreditosOptantesSimplesNacional() {
        List<Credito> creditos = creditoRepository.findBySimplesNacional(true);

        assertNotNull(creditos);
        assertEquals(2, creditos.size());
        assertTrue(creditos.stream().allMatch(Credito::isSimplesNacional));
    }

    @Test
    void findBySimplesNacional_DeveRetornarCreditosNaoOptantesSimplesNacional() {
        List<Credito> creditos = creditoRepository.findBySimplesNacional(false);

        assertNotNull(creditos);
        assertEquals(1, creditos.size());
        assertFalse(creditos.get(0).isSimplesNacional());
    }

    @Test
    void save_DeveSalvarCredito_QuandoCreditoValido() {
        Credito novoCredito = new Credito(
                "111222",
                "5566778",
                LocalDate.of(2024, 3, 1),
                new BigDecimal("2500.00"),
                "ISSQN",
                true,
                new BigDecimal("5.0"),
                new BigDecimal("50000.00"),
                new BigDecimal("8000.00"),
                new BigDecimal("42000.00")
        );

        Credito creditoSalvo = creditoRepository.save(novoCredito);

        assertNotNull(creditoSalvo);
        assertNotNull(creditoSalvo.getId());
        assertEquals("111222", creditoSalvo.getNumeroCredito());
        assertEquals("5566778", creditoSalvo.getNumeroNfse());

        Optional<Credito> creditoEncontrado = creditoRepository.findByNumeroCredito("111222");
        assertTrue(creditoEncontrado.isPresent());
        assertEquals("111222", creditoEncontrado.get().getNumeroCredito());
    }

    @Test
    void delete_DeveRemoverCredito_QuandoCreditoExistir() {
        Optional<Credito> creditoAntes = creditoRepository.findByNumeroCredito("123456");
        assertTrue(creditoAntes.isPresent());

        creditoRepository.delete(creditoAntes.get());

        Optional<Credito> creditoDepois = creditoRepository.findByNumeroCredito("123456");
        assertFalse(creditoDepois.isPresent());
    }
}