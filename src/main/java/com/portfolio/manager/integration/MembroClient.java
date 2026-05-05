package com.portfolio.manager.integration;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class MembroClient {

    private final RestClient restClient;

    public MembroClient() {
        this.restClient = RestClient.create("http://localhost:8080/api/externa/membros");
    }

    public Optional<MembroDto> buscarMembroPorId(Long id) {
        try {
            MembroDto membro = restClient.get()
                    .uri("/{id}", id)
                    .retrieve()
                    .body(MembroDto.class);
            return Optional.ofNullable(membro);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
