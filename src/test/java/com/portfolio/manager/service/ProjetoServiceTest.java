package com.portfolio.manager.service;

import com.portfolio.manager.dto.request.ProjetoRequest;
import com.portfolio.manager.entity.Projeto;
import com.portfolio.manager.entity.StatusProjeto;
import com.portfolio.manager.exception.RegraNegocioException;
import com.portfolio.manager.integration.MembroClient;
import com.portfolio.manager.integration.MembroDto;
import com.portfolio.manager.repository.ProjetoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProjetoServiceTest {

    @InjectMocks
    private ProjetoService projetoService;

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private MembroClient membroClient;

    private Projeto projetoPadrao;
    private MembroDto membroPadrao;

    @BeforeEach
    void setUp() {
        projetoPadrao = Projeto.builder()
                .id(1L)
                .nome("Projeto Teste")
                .status(StatusProjeto.EM_ANALISE)
                .idGerenteResponsavel(1L)
                .membros(new HashSet<>())
                .orcamentoTotal(new BigDecimal("50000"))
                .build();

        membroPadrao = new MembroDto(2L, "Maria Souza", "funcionario");
    }

    @Test
    void criarProjeto_DeveSalvarComSucesso_QuandoGerenteExiste() {
        ProjetoRequest request = new ProjetoRequest("Projeto Teste", LocalDate.now(), LocalDate.now().plusMonths(2), new BigDecimal("50000"), "Desc", 1L);
        when(membroClient.buscarMembroPorId(1L)).thenReturn(Optional.of(new MembroDto(1L, "João", "gerente")));
        when(projetoRepository.save(any(Projeto.class))).thenReturn(projetoPadrao);

        Projeto salvo = projetoService.criarProjeto(request);

        assertNotNull(salvo);
        assertEquals(StatusProjeto.EM_ANALISE, salvo.getStatus());
        verify(projetoRepository, times(1)).save(any(Projeto.class));
    }

    @Test
    void criarProjeto_DeveLancarExcecao_QuandoGerenteNaoExiste() {
        ProjetoRequest request = new ProjetoRequest("Projeto Teste", null, null, null, null, 99L);
        when(membroClient.buscarMembroPorId(99L)).thenReturn(Optional.empty());

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> projetoService.criarProjeto(request));
        assertEquals("Gerente responsável não encontrado.", exception.getMessage());
        verify(projetoRepository, never()).save(any());
    }

    @Test
    void excluirProjeto_DeveExcluir_QuandoStatusPermitido() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));

        Projeto excluido = projetoService.excluirProjeto(1L);

        assertNotNull(excluido);
        verify(projetoRepository, times(1)).delete(projetoPadrao);
    }

    @Test
    void excluirProjeto_DeveLancarExcecao_QuandoStatusProibido() {
        projetoPadrao.setStatus(StatusProjeto.INICIADO);
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));

        assertThrows(RegraNegocioException.class, () -> projetoService.excluirProjeto(1L));
        verify(projetoRepository, never()).delete(any(Projeto.class));
    }

    @Test
    void avancarStatus_DeveAvancarCorretamente_QuandoSequenciaValida() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));
        when(projetoRepository.save(any(Projeto.class))).thenReturn(projetoPadrao);

        Projeto atualizado = projetoService.avancarStatus(1L);

        assertEquals(StatusProjeto.ANALISE_REALIZADA, atualizado.getStatus());
    }

    @Test
    void associarMembro_DeveLancarExcecao_QuandoMembroAtingiuLimiteDeProjetos() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));
        when(membroClient.buscarMembroPorId(2L)).thenReturn(Optional.of(membroPadrao));
        when(projetoRepository.countProjetosAtivosPorMembro(eq(2L), anyList())).thenReturn(3L);

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> projetoService.associarMembro(1L, 2L));
        assertEquals("Este funcionário já está no limite de 3 projetos ativos.", exception.getMessage());
    }

    @Test
    void associarMembro_DeveAssociarComSucesso() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));
        when(membroClient.buscarMembroPorId(2L)).thenReturn(Optional.of(membroPadrao));
        when(projetoRepository.countProjetosAtivosPorMembro(eq(2L), anyList())).thenReturn(1L);
        String nomeAssociado = projetoService.associarMembro(1L, 2L);

        assertEquals("Maria Souza", nomeAssociado);
        assertTrue(projetoPadrao.getMembros().contains(2L));
        verify(projetoRepository, times(1)).save(projetoPadrao);
    }

    @Test
    void gerarRelatorio_DeveRetornarResumoCorreto() {
        projetoPadrao.setDataRealTermino(LocalDate.now().plusDays(10));
        projetoPadrao.setDataInicio(LocalDate.now());
        projetoPadrao.setStatus(StatusProjeto.ENCERRADO);
        projetoPadrao.getMembros().add(2L);

        when(projetoRepository.findAll()).thenReturn(java.util.List.of(projetoPadrao));

        var relatorio = projetoService.gerarRelatorio();

        assertNotNull(relatorio);
        assertEquals(1, relatorio.quantidadeProjetosPorStatus().get("ENCERRADO"));
        assertEquals(new BigDecimal("50000"), relatorio.totalOrcadoPorStatus().get("ENCERRADO"));
        assertEquals(1L, relatorio.totalMembrosUnicosAlocados());
    }

    @Test
    void cancelarProjeto_DeveMudarStatusParaCancelado() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));
        when(projetoRepository.save(any(Projeto.class))).thenReturn(projetoPadrao);

        Projeto cancelado = projetoService.cancelarProjeto(1L);

        assertEquals(StatusProjeto.CANCELADO, cancelado.getStatus());
    }

    @Test
    void associarMembro_DeveLancarExcecao_QuandoTentarAdicionarOGerente() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> projetoService.associarMembro(1L, 1L));
        assertEquals("Este usuário já é o gerente responsável por este projeto.", exception.getMessage());
    }

    @Test
    void associarMembro_DeveLancarExcecao_QuandoMembroJaEstiverNoProjeto() {
        projetoPadrao.getMembros().add(2L);
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> projetoService.associarMembro(1L, 2L));
        assertEquals("Este membro já está associado a este projeto.", exception.getMessage());
    }

    @Test
    void associarMembro_DeveLancarExcecao_QuandoNaoForFuncionario() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));
        MembroDto membroGerente = new MembroDto(3L, "Carlos", "gerente");
        when(membroClient.buscarMembroPorId(3L)).thenReturn(Optional.of(membroGerente));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> projetoService.associarMembro(1L, 3L));
        assertEquals("Apenas funcionários podem ser associados a um projeto.", exception.getMessage());
    }

    @Test
    void avancarStatus_DeveLancarExcecao_QuandoProjetoEncerrado() {
        projetoPadrao.setStatus(StatusProjeto.ENCERRADO);
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoPadrao));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> projetoService.avancarStatus(1L));
        assertEquals("Projetos encerrados ou cancelados não podem avançar de status.", exception.getMessage());
    }
}
