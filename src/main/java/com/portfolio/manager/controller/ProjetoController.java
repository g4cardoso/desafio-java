package com.portfolio.manager.controller;

import com.portfolio.manager.dto.request.ProjetoRequest;
import com.portfolio.manager.dto.response.ProjetoResponse;
import com.portfolio.manager.dto.response.ResumoPortfolioResponse;
import com.portfolio.manager.entity.Projeto;
import com.portfolio.manager.entity.StatusProjeto;
import com.portfolio.manager.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/api/projetos")
@RequiredArgsConstructor
@Tag(name = "Projetos", description = "Gerenciamento do Portfólio de Projetos")
public class ProjetoController {
    private final ProjetoService projetoService;

    @PostMapping
    @Operation(summary = "Criar um novo projeto")
    public ResponseEntity<ProjetoResponse> criar(@RequestBody @Valid ProjetoRequest request) {
        Projeto projeto = projetoService.criarProjeto(request);
        return ResponseEntity.status(201).body(converterParaResponse(projeto));
    }

    @GetMapping
    @Operation(summary = "Listar projetos com paginação e filtros opcionais")
    public ResponseEntity<Page<ProjetoResponse>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) StatusProjeto status,
            Pageable pageable) {

        Page<Projeto> projetos = projetoService.listarProjetos(nome, status, pageable);
        return ResponseEntity.ok(projetos.map(this::converterParaResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por ID")
    public ResponseEntity<ProjetoResponse> buscarPorId(@PathVariable Long id) {
        Projeto projeto = projetoService.buscarPorId(id);
        return ResponseEntity.ok(converterParaResponse(projeto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir projeto (caso as regras permitam)")
    public ResponseEntity<Map<String, Object>>excluir(@PathVariable Long id) {
        Projeto projetoExcluido = projetoService.excluirProjeto(id);

        Map<String, Object> response = Map.of(
                "mensagem", "Projeto excluído com sucesso!",
                "id", projetoExcluido.getId(),
                "nome", projetoExcluido.getNome()
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Alterar o status do projeto")
    public ResponseEntity<ProjetoResponse> alterarStatus(
            @PathVariable Long id,
            @RequestParam StatusProjeto novoStatus) {
        Projeto projeto = projetoService.alterarStatus(id, novoStatus);
        return ResponseEntity.ok(converterParaResponse(projeto));
    }

    @PostMapping("/{id}/membros/{membroId}")
    @Operation(summary = "Associar um membro ao projeto")
    public ResponseEntity<Map<String, String>> associarMembro(@PathVariable Long id, @PathVariable Long membroId) {
       String nomeMembro = projetoService.associarMembro(id, membroId);
        Map<String, String> response = Map.of(
                "mensagem", "Membro '" + nomeMembro + "' associado ao projeto com sucesso!"
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/relatorio")
    @Operation(summary = "Gerar relatório resumido do portfólio")
    public ResponseEntity<ResumoPortfolioResponse> relatorio() {
        return ResponseEntity.ok(projetoService.gerarRelatorio());
    }

    private ProjetoResponse converterParaResponse(Projeto p) {
        return new ProjetoResponse(
                p.getId(), p.getNome(), p.getDataInicio(), p.getPrevisaoTermino(),
                p.getDataRealTermino(), p.getOrcamentoTotal(), p.getDescricao(),
                p.getStatus(), p.getRisco(), p.getIdGerenteResponsavel()
        );
    }

    @PatchMapping("/{id}/status/avancar")
    @Operation(summary = "Avançar o projeto para o próximo status na sequência lógica")
    public ResponseEntity<Map<String, Object>> avancarStatus(@PathVariable Long id) {
        Projeto projeto = projetoService.avancarStatus(id);

        return ResponseEntity.ok(Map.of(
                "mensagem", "Status avançado com sucesso!",
                "projeto", projeto.getNome(),
                "statusAtual", projeto.getStatus()
        ));
    }

    @PatchMapping("/{id}/status/cancelar")
    @Operation(summary = "Cancelar o projeto (permitido a qualquer momento)")
    public ResponseEntity<Map<String, Object>> cancelarProjeto(@PathVariable Long id) {
        Projeto projeto = projetoService.cancelarProjeto(id);

        return ResponseEntity.ok(Map.of(
                "mensagem", "Projeto cancelado com sucesso!",
                "projeto", projeto.getNome(),
                "statusAtual", projeto.getStatus()
        ));
    }
}
