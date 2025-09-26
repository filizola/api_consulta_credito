package com.example.apiconsultacredito.enums;

public enum TipoConsulta {
    POR_NFSE("POR_NFSE"),
    POR_NUMERO_CREDITO("POR_NUMERO_CREDITO"),
    POR_TIPO_CREDITO("POR_TIPO_CREDITO"),
    VERIFICAR_EXISTENCIA("VERIFICAR_EXISTENCIA"),
    HEALTH_CHECK("HEALTH_CHECK");

    private final String valor;

    TipoConsulta(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}