package com.portfolio.manager.service;
import com.portfolio.manager.dto.request.ProjetoRequest;
import com.portfolio.manager.dto.response.ResumoPortfolioResponse;
import com.portfolio.manager.entity.Projeto;
import com.portfolio.manager.entity.StatusProjeto;
import com.portfolio.manager.exception.RegraNegocioException;
import com.portfolio.manager.integration.MembroClient;
import com.portfolio.manager.integration.MembroDto;
import com.portfolio.manager.repository.ProjetoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjetoService {

    private final ProjetoRepository projetoRepository;

    private final MembroClient membroClient;

    @Transactional
    public Projeto criarProjeto(ProjetoRequest request) {
        membroClient.buscarMembroPorId(request.idGerenteResponsavel())
                .orElseThrow(() -> new RegraNegocioException("Gerente responsável não encontrado."));

        Projeto projeto = Projeto.builder()
                .nome(request.nome())
                .dataInicio(request.dataInicio())
                .previsaoTermino(request.previsaoTermino())
                .orcamentoTotal(request.orcamentoTotal())
                .descricao(request.descricao())
                .idGerenteResponsavel(request.idGerenteResponsavel())
                .status(StatusProjeto.EM_ANALISE)
                .build();

        return projetoRepository.save(projeto);
    }

    @Transactional
    public Projeto excluirProjeto(Long id) {
        Projeto projeto = buscarPorId(id);

        if (!projeto.isExclusaoPermitida()) {
            throw new RegraNegocioException("Projetos com status " + projeto.getStatus() + " não podem ser excluídos.");
        }

        projetoRepository.delete(projeto);

        return projeto;
    }

    @Transactional
    public Projeto alterarStatus(Long id, StatusProjeto novoStatus) {
        Projeto projeto = buscarPorId(id);

        if (!projeto.getStatus().podeTransitarPara(novoStatus)) {
            throw new RegraNegocioException("Transição de status inválida de " + projeto.getStatus() + " para " + novoStatus);
        }

        projeto.setStatus(novoStatus);
        return projetoRepository.save(projeto);
    }

    @Transactional
    public String associarMembro(Long projetoId, Long membroId) {
        Projeto projeto = buscarPorId(projetoId);

        if (membroId.equals(projeto.getIdGerenteResponsavel())) {
            throw new RegraNegocioException("Este usuário já é o gerente responsável por este projeto.");
        }

        if (projeto.getMembros().contains(membroId)) {
            throw new RegraNegocioException("Este membro já está associado a este projeto.");
        }

        if (projeto.getMembros().size() >= 10) {
            throw new RegraNegocioException("O projeto atingiu o limite máximo de 10 membros.");
        }

        MembroDto membro = membroClient.buscarMembroPorId(membroId)
                .orElseThrow(() -> new RegraNegocioException("Membro não encontrado na API externa."));

        if (!"funcionário".equalsIgnoreCase(membro.atribuicao()) && !"funcionario".equalsIgnoreCase(membro.atribuicao())) {
            throw new RegraNegocioException("Apenas funcionários podem ser associados a um projeto.");
        }

        long projetosAtivos = projetoRepository.countProjetosAtivosPorMembro(
                membroId,
                List.of(StatusProjeto.ENCERRADO, StatusProjeto.CANCELADO)
        );

        if (projetosAtivos >= 3) {
            throw new RegraNegocioException("Este funcionário já está no limite de 3 projetos ativos.");
        }

        projeto.getMembros().add(membroId);
        projetoRepository.save(projeto);

        return membro.nome();
    }

    public Projeto buscarPorId(Long id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Projeto não encontrado."));
    }

    public Page<Projeto> listarProjetos(String nome, StatusProjeto status, Pageable pageable) {
        Specification<Projeto> spec = Specification.where((root, query, cb) -> cb.conjunction());

        if (nome != null && !nome.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        return projetoRepository.findAll(spec,pageable);
    }

    public ResumoPortfolioResponse gerarRelatorio() {
        List<Projeto> todosProjetos = projetoRepository.findAll();

        var qtdPorStatus = todosProjetos.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus().name(),
                        Collectors.counting()
                ));

        var orcamentoPorStatus = todosProjetos.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus().name(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                p -> p.getOrcamentoTotal() != null ? p.getOrcamentoTotal() : BigDecimal.ZERO,
                                BigDecimal::add
                        )
                ));

        var projetosEncerrados = todosProjetos.stream()
                .filter(p -> p.getStatus() == StatusProjeto.ENCERRADO && p.getDataInicio() != null && p.getDataRealTermino() != null)
                .toList();

        double mediaDuracao = projetosEncerrados.stream()
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getDataInicio(), p.getDataRealTermino()))
                .average()
                .orElse(0.0);

        long totalMembrosUnicos = todosProjetos.stream()
                .flatMap(p -> p.getMembros().stream())
                .distinct()
                .count();

        return new ResumoPortfolioResponse(qtdPorStatus, orcamentoPorStatus, mediaDuracao, totalMembrosUnicos);
    }


    @Transactional
    public Projeto avancarStatus(Long id) {
        Projeto projeto = buscarPorId(id);
        StatusProjeto statusAtual = projeto.getStatus();

        if (statusAtual == StatusProjeto.ENCERRADO || statusAtual == StatusProjeto.CANCELADO) {
            throw new RegraNegocioException("Projetos encerrados ou cancelados não podem avançar de status.");
        }

        StatusProjeto proximoStatus = obterProximoStatus(statusAtual);

        return alterarStatus(id, proximoStatus);
    }

    @Transactional
    public Projeto cancelarProjeto(Long id) {
        return alterarStatus(id, StatusProjeto.CANCELADO);
    }

    private StatusProjeto obterProximoStatus(StatusProjeto atual) {
        return switch (atual) {
            case EM_ANALISE -> StatusProjeto.ANALISE_REALIZADA;
            case ANALISE_REALIZADA -> StatusProjeto.ANALISE_APROVADA;
            case ANALISE_APROVADA -> StatusProjeto.INICIADO;
            case INICIADO -> StatusProjeto.PLANEJADO;
            case PLANEJADO -> StatusProjeto.EM_ANDAMENTO;
            case EM_ANDAMENTO -> StatusProjeto.ENCERRADO;
            default -> throw new RegraNegocioException("Não há próximo status válido.");
        };
    }
}
