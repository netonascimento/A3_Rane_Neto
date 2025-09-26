package com.example.gestao.domain;

import java.time.LocalDate;

public class ProjetoEquipe {
    private Projeto projeto;
    private Equipe equipe;
    private LocalDate dataInicioVinculo;

    public ProjetoEquipe(Projeto projeto, Equipe equipe, LocalDate dataInicioVinculo) {
        this.projeto = projeto;
        this.equipe = equipe;
        this.dataInicioVinculo = dataInicioVinculo;
    }

    public Projeto getProjeto() {
        return projeto;
    }

    public Equipe getEquipe() {
        return equipe;
    }

    public LocalDate getDataInicioVinculo() {
        return dataInicioVinculo;
    }
}
