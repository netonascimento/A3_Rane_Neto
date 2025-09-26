package com.example.gestao.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class Usuario {
    private Long id;
    private String nomeCompleto;
    private String cpf;
    private String email;
    private String cargo;
    private Perfil perfil;
    private String login;
    private String senhaHash;
    private boolean ativo;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public Usuario(Long id,
                   String nomeCompleto,
                   String cpf,
                   String email,
                   String cargo,
                   Perfil perfil,
                   String login,
                   String senhaHash,
                   boolean ativo,
                   LocalDateTime criadoEm,
                   LocalDateTime atualizadoEm) {
        this.id = id;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.email = email;
        this.cargo = cargo;
        this.perfil = perfil;
        this.login = login;
        this.senhaHash = senhaHash;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public static Usuario novo(String nomeCompleto,
                               String cpf,
                               String email,
                               String cargo,
                               Perfil perfil,
                               String login,
                               String senhaHash) {
        return new Usuario(null, nomeCompleto, cpf, email, cargo, perfil, login, senhaHash, true,
                LocalDateTime.now(), LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }

    public String getCargo() {
        return cargo;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public String getLogin() {
        return login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void atualizarSenha(String novaSenhaHash) {
        this.senhaHash = novaSenhaHash;
        this.atualizadoEm = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(id, usuario.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
