package com.example.gestao.dto;

import java.time.LocalDate;

public record VincularEquipeProjetoRequest(
        Long projetoId,
        Long equipeId,
        Long usuarioExecutorId,
        LocalDate dataInicioVinculo
) {}
