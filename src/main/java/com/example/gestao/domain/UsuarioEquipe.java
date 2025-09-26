package com.example.gestao.domain;

import java.time.LocalDateTime;

public class UsuarioEquipe {
    private Usuario usuario;
    private Equipe equipe;
    private LocalDateTime dataAdicao;
    private Usuario adicionadoPor;
    private boolean ativo;

    public UsuarioEquipe(Usuario usuario, Equipe equipe, LocalDateTime dataAdicao, Usuario adicionadoPor, boolean ativo) {
        this.usuario = usuario;
        this.equipe = equipe;
        this.dataAdicao = dataAdicao;
        this.adicionadoPor = adicionadoPor;
        this.ativo = ativo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Equipe getEquipe() {
        return equipe;
    }

    public LocalDateTime getDataAdicao() {
        return dataAdicao;
    }

    public Usuario getAdicionadoPor() {
        return adicionadoPor;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
