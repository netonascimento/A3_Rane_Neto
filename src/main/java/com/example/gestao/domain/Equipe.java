package com.example.gestao.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class Equipe {
    private Long id;
    private String nome;
    private String descricao;
    private boolean ativo;
    private LocalDateTime criadoEm;

    public Equipe(Long id, String nome, String descricao, boolean ativo, LocalDateTime criadoEm) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
    }

    public static Equipe nova(String nome, String descricao) {
        return new Equipe(null, nome, descricao, true, LocalDateTime.now());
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

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Equipe equipe = (Equipe) o;
        return Objects.equals(id, equipe.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
