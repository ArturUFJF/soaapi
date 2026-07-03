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
