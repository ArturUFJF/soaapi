# 🎓 SOAAPI - Sistema de Oferta e Acompanhamento de Estágios

Uma API RESTful desenvolvida em **Spring Boot 3** e **Java 17** para conectar o ecossistema acadêmico ao mercado de trabalho. O sistema gerencia a publicação, visualização e candidatura a vagas de estágio (mercado) e oportunidades de pesquisa (acadêmicas), garantindo segurança e integridade de dados através de um rigoroso controle de acesso por perfis.

---

## 🚀 Principais Funcionalidades

* **Autenticação e Autorização:** Sistema stateless utilizando JWT (JSON Web Token) com Spring Security.
* **Controle de Perfis (RBAC):** Mapeamento de permissões granulares para 4 atores (Administrador Geral, Estudante, Docente e Contratante).
* **Blindagem de Autoria (RF18):** Proteção de recursos baseada no usuário logado. Docentes só editam suas próprias vagas acadêmicas, estudantes só cancelam suas próprias candidaturas, etc.
* **Arquitetura de Herança:** Modelagem avançada com JPA (`@Inheritance(strategy = InheritanceType.JOINED)`) para Usuários e Vagas.
* **Documentação Dinâmica:** Interface interativa e testável gerada automaticamente via Swagger UI.
* **Data Seeding:** Injeção automática de um Administrador mestre no banco ao iniciar a aplicação pela primeira vez.

---

## 🛠️ Tecnologias Utilizadas

* **Linguagem:** Java 17
* **Framework:** Spring Boot 3
* **Banco de Dados:** PostgreSQL
* **ORM:** Hibernate / Spring Data JPA
* **Segurança:** Spring Security + JWT
* **Mapeamento de Objetos:** ModelMapper
* **Documentação de API:** Springdoc OpenAPI (Swagger)
* **Utilitários:** Lombok

---

## 📋 Documentação de Requisitos

O detalhamento completo dos requisitos funcionais, requisitos não funcionais e regras de negócio que guiaram o desenvolvimento deste sistema pode ser visualizado no nosso board interativo:

👉 **[Acessar Board de Requisitos no Miro](https://miro.com/welcomeonboard/ZFl3a2IxSnJMTmVwbndHemdKQVhiNWVheGI5Qkw5RDdaSmRDQUgvbVdrVERjU3Y0SGphNXVqdmhUOGJUcUNUemlUZE9Sa3AxaGg1Qk55Nzd2TW13cW9hazVmSndhRU12L3FpU1hnYmxiMkVqS3pTOEppNE8xcDJpSWtjeEtLWkhNakdSWkpBejJWRjJhRnhhb1UwcS9BPT0hdjE=?share_link_id=712372169909)**

---

## 🏗️ Modelagem de Domínio (Diagrama de Classes)

O sistema foi desenhado para evitar duplicação de dados e garantir a integridade relacional. Abaixo está a modelagem principal das Entidades do banco de dados:

```mermaid
classDiagram
    %% ==========================================
    %% ENTIDADES (Modelo de Domínio)
    %% ==========================================
    class Usuario {
        -Long id
        -String nome
        -String email
        -String senha
        -String cpf
    }
    
    class Admin {
    }
    
    class Estudante {
        -String matricula
        -String curso
        -Integer periodo
        -String linkLattes
        -String linkGitHub
    }
    
    class Docente {
    }
    
    class Contratante {
        -String nomeEmpresa
        -String cnpj
        -String descricao
        -String cargoRecrutador
        -String telefoneComercial
        -String cep
        -String cidade
        -String estadoUF
        -String logradouro
        -String numero
    }
    
    class Universidade {
        -Long id
        -String nome
        -String sigla
        -String dominio
    }
    
    class Competencia {
        -Long id
        -String nome
    }
    
    class Categoria {
        -Long id
        -String nome
        -String sigla
        -String descricao
        -Integer cargaHorariaMinima
        -Integer cargaHorariaMaxima
    }
    
    class Vaga {
        -Long id
        -String titulo
        -String descricao
        -String requisitos
        -BigDecimal remuneracao
        -LocalDateTime dataPublicacao
        -LocalDateTime dataLimite
    }
    
    class VagaAcademica {
    }
    
    class VagaMercado {
    }
    
    class Candidatura {
        -Long id
        -LocalDateTime dataInscricao
        -String curriculo
    }

    %% HERANÇAS
    Usuario <|-- Admin
    Usuario <|-- Estudante
    Usuario <|-- Docente
    Usuario <|-- Contratante
    
    Vaga <|-- VagaAcademica
    Vaga <|-- VagaMercado

    %% RELACIONAMENTOS
    Estudante "*" --> "1" Universidade : estuda em
    Estudante "*" --> "*" Competencia : possui
    Docente "*" --> "1" Universidade : leciona em
    
    Vaga "*" --> "1" Categoria : pertence a
    VagaAcademica "*" --> "1" Docente : criada por
    
    VagaMercado "*" --> "1" Contratante : criada por
    VagaMercado "*" --> "*" Universidade : direcionada a
    
    Candidatura "*" --> "1" Estudante : realizada por
    Candidatura "*" --> "1" Vaga : concorre a
```

---

## ⚙️ Como Executar o Projeto

### Pré-requisitos
* **Java 17** instalado na máquina.
* **PostgreSQL** instalado e rodando na porta padrão (`5432`).
* **Maven** (O projeto utiliza o Maven Wrapper embutido).

### Passos para rodar localmente

1. **Clone o repositório:**
   ```bash
   git clone [https://github.com/SEU_USUARIO/soaapi.git](https://github.com/SEU_USUARIO/soaapi.git)
   cd soaapi
   ```

2. **Configure o Banco de Dados:**
   Acesse o pgAdmin ou terminal do PostgreSQL e crie um banco de dados vazio chamado `soaapi_db`. As credenciais padrão mapeadas no `application.properties` são:
   * **URL:** `jdbc:postgresql://localhost:5432/soaapi_db`
   * **Usuário:** `postgres` *(Altere no arquivo se necessário)*
   * **Senha:** `postgres` *(Altere no arquivo se necessário)*

3. **Inicie a Aplicação:**
   No diretório raiz do projeto, execute o comando:
   ```bash
   .\mvnw spring-boot:run
   ```

   > **Nota:** Na primeira execução, o Hibernate criará todas as tabelas automaticamente (`ddl-auto=update`). O `DataSeeder` da aplicação injetará um **Administrador Geral** no banco de dados para os primeiros acessos.

---

## 📚 Documentação da API (Swagger)

Com a aplicação rodando, acesse a interface do Swagger no navegador para explorar, testar todos os endpoints e validar os esquemas de entrada/saída (DTOs):

👉 **URL de Acesso:** `http://localhost:8080/swagger-ui/index.html`

Para testar as rotas protegidas:
1. Realize um `POST` em `/api/v1/usuarios/auth` com as credenciais válidas.
2. Copie o Token JWT retornado.
3. Clique no botão **"Authorize"** no topo da página do Swagger, cole o token e feche a janela. As requisições subsequentes enviarão o token no Header `Authorization` automaticamente.

---

## 🛡️ Regras de Acesso e Perfis

* **Público (`PermitAll`):** Cadastro inicial de Estudantes, Docentes e Contratantes. Visualização de categorias e competências. Login genérico.
* **ESTUDANTE:** Visualização de feed de vagas (paginado) e fluxo completo de candidaturas (aplicar/cancelar).
* **DOCENTE:** Criação e gerenciamento de *Vagas Acadêmicas*.
* **CONTRATANTE:** Criação e gerenciamento de *Vagas de Mercado*.
* **ADMIN_GERAL:** Acesso total (CRUD) a infraestrutura base (Universidades, Categorias, Competências, moderação de Contratantes) e poderes de sobrescrita para deleção/moderação de Vagas e Candidaturas irregulares.

---
*Desenvolvido por Artur Castro e João Pedro Reis como projeto avaliativo da disciplina de Desenvolvimento Back-End. 2026.*
