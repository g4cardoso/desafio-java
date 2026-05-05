package com.portfolio.manager.dto.response;

import java.math.BigDecimal;
import java.util.Map;

public record ResumoPortfolioResponse(
        Map<String, Long> quantidadeProjetosPorStatus,
        Map<String, BigDecimal> totalOrcadoPorStatus,
        Double mediaDuracaoDiasProjetosEncerrados,
        Long totalMembrosUnicosAlocados
) {
}
