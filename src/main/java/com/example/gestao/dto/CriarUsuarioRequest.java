package com.example.gestao.dto;

import com.example.gestao.domain.Perfil;

public record CriarUsuarioRequest(
        String nomeCompleto,
        String cpf,
        String email,
        String cargo,
        Perfil perfil,
        String login,
        String senhaPura
) {}
