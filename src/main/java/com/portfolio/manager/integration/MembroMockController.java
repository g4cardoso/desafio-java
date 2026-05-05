package com.portfolio.manager.integration;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/externa/membros")
public class MembroMockController {

    private final List<MembroDto> membrosMockados = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    public MembroMockController() {
        membrosMockados.add(new MembroDto(geradorId.getAndIncrement(), "gerente", "gerente"));
        membrosMockados.add(new MembroDto(geradorId.getAndIncrement(), "funcionario1", "funcionario"));
        membrosMockados.add(new MembroDto(geradorId.getAndIncrement(), "funcionario2", "funcionario"));
    }

    @PostMapping
    public ResponseEntity<MembroDto> criarMembro(@RequestBody MembroDto request) {
        MembroDto novoMembro = new MembroDto(geradorId.getAndIncrement(), request.nome(), request.atribuicao());
        membrosMockados.add(novoMembro);
        return ResponseEntity.status(201).body(novoMembro);
    }

    @GetMapping
    public ResponseEntity<List<MembroDto>> listarMembros() {
        return ResponseEntity.ok(membrosMockados);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembroDto> buscarPorId(@PathVariable Long id) {
        return membrosMockados.stream()
                .filter(m -> m.id().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
