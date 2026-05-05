# Portfolio Manager API

Uma API REST completa para o gerenciamento de portfólio de projetos de uma empresa, permitindo o acompanhamento do ciclo de vida de cada projeto, desde a análise de viabilidade até a finalização.

## 🚀 Tecnologias Utilizadas

Este projeto foi desenvolvido com as tecnologias mais modernas do ecossistema Java:

* **Java 21** (Utilizando *Records*, *Switch Expressions* e novos recursos da linguagem)
* **Spring Boot 3.2+** (Web, Data JPA, Security)
* **PostgreSQL** (Banco de dados relacional)
* **Docker & Docker Compose** (Containerização completa com *Multi-stage build*)
* **Swagger / OpenAPI** (Documentação interativa)
* **JUnit 5 & Mockito** (Testes Unitários com alta cobertura)

## 🏛️ Arquitetura e Padrões

O projeto foi estruturado focando em manutenibilidade e escalabilidade:
* **Padrão MVC** com separação clara de responsabilidades (Controller, Service, Repository, Entity, DTO).
* **Clean Code & SOLID:** Regras de negócio isoladas na camada de serviço e modelo de domínio rico.
* **Tratamento Global de Exceções** utilizando `@ControllerAdvice` para retornos JSON padronizados.
* **DTOs Imutáveis** para transferência segura de dados entre as camadas.

## ⚙️ Funcionalidades e Regras de Negócio Implementadas

- **Gestão de Projetos:** CRUD completo com paginação e filtros dinâmicos.
- **Cálculo Dinâmico de Risco:** Classificação automática (Baixo, Médio ou Alto) baseada no orçamento e prazo.
- **Transição Segura de Status:** Bloqueio de saltos de etapas (ex: *Em Análise -> Análise Realizada -> ... -> Encerrado*).
- **Proteção de Dados:** Projetos iniciados, em andamento ou encerrados não podem ser excluídos.
- **Integração de Membros:** Consumo de uma API externa (mockada no próprio projeto) para validar e associar funcionários aos projetos, respeitando os limites de lotação (máximo 10 membros por projeto e máximo 3 projetos por membro).
- **Relatório Gerencial:** Endpoint dedicado para gerar o resumo do portfólio (totais orçados, média de duração e membros únicos).

---

## 🛠️ Como executar o projeto

Graças à containerização, você não precisa ter o Java, Maven ou o PostgreSQL instalados na sua máquina. O Docker cuidará de tudo!

### Pré-requisitos
* Docker e Docker Compose instalados.
* Git.

### Passos para execução

1. Suba a aplicação e o banco de dados via Docker:
   ```bash
     docker compose up -d --build
   ``` 
2. Acompanhe os logs (opcional):
   ```bash
     docker logs -f portfolio_api
    ```

## 🔒 Segurança (Autenticação)
A API está protegida por Spring Security (Basic Auth). Para realizar as requisições, utilize as credenciais padrão configuradas em memória:

* Usuário: admin

* Senha: senha123


##  📚 Documentação da API (Swagger)

  A documentação interativa de todos os endpoints e schemas está disponível através do Swagger UI.

Com a aplicação rodando, acesse em seu navegador:
👉 http://localhost:8080/swagger-ui.html

(Lembre-se de clicar no botão verde "Authorize" no canto superior direito da tela e inserir as credenciais mencionadas acima para desbloquear os testes na própria interface).