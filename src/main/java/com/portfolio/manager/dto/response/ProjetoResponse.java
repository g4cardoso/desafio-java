package com.portfolio.manager.dto.response;

import com.portfolio.manager.entity.RiscoProjeto;
import com.portfolio.manager.entity.StatusProjeto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjetoResponse(
        Long id,
        String nome,
        LocalDate dataInicio,
        LocalDate previsaoTermino,
        LocalDate dataRealTermino,
        BigDecimal orcamentoTotal,
        String descricao,
        StatusProjeto status,
        RiscoProjeto risco,
        Long idGerenteResponsavel
) {
}
