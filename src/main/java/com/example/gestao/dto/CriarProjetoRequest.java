package com.example.gestao.dto;

import com.example.gestao.domain.StatusProjeto;

import java.time.LocalDate;

public record CriarProjetoRequest(
        String nome,
        String descricao,
        LocalDate dataInicio,
        LocalDate dataTerminoPrevista,
        StatusProjeto status,
        Long gerenteResponsavelId
) {}
