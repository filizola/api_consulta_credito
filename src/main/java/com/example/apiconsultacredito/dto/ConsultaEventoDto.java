package com.example.apiconsultacredito.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class ConsultaEventoDto {

    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @JsonProperty("endpoint")
    private String endpoint;

    @JsonProperty("parametro")
    private String parametro;

    @JsonProperty("tipoConsulta")
    private String tipoConsulta;

    @JsonProperty("resultadosEncontrados")
    private Integer resultadosEncontrados;

    @JsonProperty("tempoExecucao")
    private Long tempoExecucao;

    @JsonProperty("sucesso")
    private Boolean sucesso;

    @JsonProperty("mensagemErro")
    private String mensagemErro;

    public ConsultaEventoDto() {
        this.timestamp = LocalDateTime.now();
        this.sucesso = true;
    }

    public ConsultaEventoDto(String endpoint, String parametro, String tipoConsulta, Integer resultadosEncontrados) {
        this();
        this.endpoint = endpoint;
        this.parametro = parametro;
        this.tipoConsulta = tipoConsulta;
        this.resultadosEncontrados = resultadosEncontrados;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getParametro() {
        return parametro;
    }

    public void setParametro(String parametro) {
        this.parametro = parametro;
    }

    public String getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(String tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    public Integer getResultadosEncontrados() {
        return resultadosEncontrados;
    }

    public void setResultadosEncontrados(Integer resultadosEncontrados) {
        this.resultadosEncontrados = resultadosEncontrados;
    }

    public Long getTempoExecucao() {
        return tempoExecucao;
    }

    public void setTempoExecucao(Long tempoExecucao) {
        this.tempoExecucao = tempoExecucao;
    }

    public Boolean getSucesso() {
        return sucesso;
    }

    public void setSucesso(Boolean sucesso) {
        this.sucesso = sucesso;
    }

    public String getMensagemErro() {
        return mensagemErro;
    }

    public void setMensagemErro(String mensagemErro) {
        this.mensagemErro = mensagemErro;
    }

    public static ConsultaEventoDto criarEventoSucesso(String endpoint, String parametro, String tipoConsulta,
                                                       Integer resultados, Long tempoExecucao) {
        ConsultaEventoDto evento = new ConsultaEventoDto(endpoint, parametro, tipoConsulta, resultados);
        evento.setTempoExecucao(tempoExecucao);
        return evento;
    }

    public static ConsultaEventoDto criarEventoErro(String endpoint, String parametro, String tipoConsulta, 
                                                    String mensagemErro, Long tempoExecucao) {
        ConsultaEventoDto evento = new ConsultaEventoDto(endpoint, parametro, tipoConsulta, 0);
        evento.setSucesso(false);
        evento.setMensagemErro(mensagemErro);
        evento.setTempoExecucao(tempoExecucao);
        return evento;
    }

    @Override
    public String toString() {
        return "ConsultaEventoDto{" +
                "timestamp=" + timestamp +
                ", endpoint='" + endpoint + '\'' +
                ", parametro='" + parametro + '\'' +
                ", tipoConsulta='" + tipoConsulta + '\'' +
                ", resultadosEncontrados=" + resultadosEncontrados +
                ", tempoExecucao=" + tempoExecucao +
                ", sucesso=" + sucesso +
                ", mensagemErro='" + mensagemErro + '\'' +
                '}';
    }
}