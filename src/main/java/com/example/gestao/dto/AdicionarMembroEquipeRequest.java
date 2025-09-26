package com.example.gestao.dto;

public record AdicionarMembroEquipeRequest(
        Long equipeId,
        Long usuarioId,
        Long adicionadoPorId
) {}
