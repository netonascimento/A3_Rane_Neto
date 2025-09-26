package com.example.gestao.domain;

public enum Perfil {
    ADMINISTRADOR,
    GERENTE,
    COLABORADOR;

    public boolean podeGerenciarProjetos() {
        return this == ADMINISTRADOR || this == GERENTE;
    }
}
