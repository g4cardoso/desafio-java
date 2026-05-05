package com.portfolio.manager.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjetoRequest(

        @NotBlank(message = "O nome do projeto é obrigatório")
        String nome,

        LocalDate dataInicio,
        LocalDate previsaoTermino,

        BigDecimal orcamentoTotal,
        String descricao,

        @NotNull(message = "O gerente responsável é obrigatório")
        Long idGerenteResponsavel
) {
}
