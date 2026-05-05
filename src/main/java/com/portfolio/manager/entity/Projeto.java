package com.portfolio.manager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projetos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "previsao_termino")
    private LocalDate previsaoTermino;

    @Column(name = "data_real_termino")
    private LocalDate dataRealTermino;

    @Column(name = "orcamento_total", precision = 15, scale = 2)
    private BigDecimal orcamentoTotal;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProjeto status;

    @Column(name = "id_gerente_responsavel")
    private Long idGerenteResponsavel;

    @ElementCollection
    @CollectionTable(name = "projeto_membros", joinColumns = @JoinColumn(name = "projeto_id"))
    @Column(name = "id_membro")
    private Set<Long> membros = new HashSet<>();

    @Transient
    public RiscoProjeto getRisco() {
        if (orcamentoTotal == null) return RiscoProjeto.BAIXO;

        long duracaoMeses = 0;
        if (dataInicio != null && previsaoTermino != null) {
            duracaoMeses = ChronoUnit.MONTHS.between(dataInicio, previsaoTermino);
        }

        boolean altoRisco = orcamentoTotal.compareTo(new BigDecimal("500000")) > 0 || duracaoMeses > 6;
        if (altoRisco) {
            return RiscoProjeto.ALTO;
        }

        boolean baixoRisco = orcamentoTotal.compareTo(new BigDecimal("100000")) <= 0 && duracaoMeses <= 3;
        if (baixoRisco) {
            return RiscoProjeto.BAIXO;
        }

        return RiscoProjeto.MEDIO;
    }

    public boolean isExclusaoPermitida() {
        return this.status != StatusProjeto.INICIADO
                && this.status != StatusProjeto.EM_ANDAMENTO
                && this.status != StatusProjeto.ENCERRADO;
    }
}
