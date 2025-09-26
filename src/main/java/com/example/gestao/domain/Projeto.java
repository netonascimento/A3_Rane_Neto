package com.example.gestao.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Projeto {
    private Long id;
    private String nome;
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate dataTerminoPrevista;
    private StatusProjeto status;
    private String motivoCancelamento;
    private Usuario gerenteResponsavel;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public Projeto(Long id,
                   String nome,
                   String descricao,
                   LocalDate dataInicio,
                   LocalDate dataTerminoPrevista,
                   StatusProjeto status,
                   String motivoCancelamento,
                   Usuario gerenteResponsavel,
                   LocalDateTime criadoEm,
                   LocalDateTime atualizadoEm) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.dataTerminoPrevista = dataTerminoPrevista;
        this.status = status;
        this.motivoCancelamento = motivoCancelamento;
        this.gerenteResponsavel = gerenteResponsavel;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public static Projeto novo(String nome,
                               String descricao,
                               LocalDate dataInicio,
                               LocalDate dataTerminoPrevista,
                               StatusProjeto status,
                               Usuario gerenteResponsavel) {
        LocalDateTime agora = LocalDateTime.now();
        return new Projeto(null, nome, descricao, dataInicio, dataTerminoPrevista, status, null, gerenteResponsavel, agora, agora);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataTerminoPrevista() {
        return dataTerminoPrevista;
    }

    public StatusProjeto getStatus() {
        return status;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public Usuario getGerenteResponsavel() {
        return gerenteResponsavel;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void atualizarStatus(StatusProjeto novoStatus, String motivo) {
        this.status = novoStatus;
        this.motivoCancelamento = motivo;
        this.atualizadoEm = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Projeto projeto = (Projeto) o;
        return Objects.equals(id, projeto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
