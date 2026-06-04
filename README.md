# Sync Reserve 🚀

**Sync Reserve** é uma API corporativa (Enterprise API) desenvolvida para gerenciar reservas de recursos corporativos de forma ágil, segura e escalável.

## 🛠 Tecnologias

O projeto foi construído utilizando as seguintes tecnologias e frameworks de ponta:

- **Java 21**
- **Spring Boot 3.3.0** (Web, Data JPA, Security, Validation, Cache, Actuator, Data Redis)
- **PostgreSQL** (Banco de dados relacional)
- **Redis** (Cache de dados)
- **Flyway** (Migrações e versionamento de banco de dados)
- **JWT (JSON Web Token)** (Autenticação e Segurança)
- **MapStruct & Lombok** (Mapeamento de objetos e redução de boilerplate)
- **Springdoc OpenAPI (Swagger)** (Documentação da API)
- **Docker & Docker Compose** (Orquestração e Contêineres)
- **JUnit 5 & Testcontainers** (Testes automatizados integrados)

## ⚙️ Pré-requisitos

Para rodar o projeto localmente, certifique-se de ter os seguintes softwares instalados na sua máquina:

- [Java 21](https://jdk.java.net/21/)
- [Maven](https://maven.apache.org/) (Opcional caso utilize o wrapper `mvnw`)
- [Docker e Docker Compose](https://www.docker.com/)

## 🚀 Como Executar

A maneira mais fácil e recomendada de iniciar a infraestrutura (PostgreSQL e Redis) e a própria aplicação é através do **Docker Compose**.

1. Clone este repositório:
   ```bash
   git clone <url-do-repositorio>
   cd sync-reserve
   ```

2. Inicie os serviços e a aplicação utilizando o Docker Compose:
   ```bash
   docker-compose up -d --build
   ```

   Os seguintes serviços serão iniciados:
   - **PostgreSQL** (Porta `5432`)
   - **Redis** (Porta `6379`)
   - **Sync Reserve API** (Porta `8080`)

3. Para executar apenas os serviços de infraestrutura (banco de dados e cache) e rodar a aplicação via IDE/Maven:
   ```bash
   docker-compose up -d postgres redis
   ```
   E em seguida, inicie o Spring Boot na sua IDE preferida ou via Maven:
   ```bash
   mvn spring-boot:run
   ```

## 📚 Documentação da API

Após iniciar a aplicação, a documentação Swagger interativa poderá ser acessada em:
- [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) (ou através da URL da sua configuração local)
- [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) (JSON OpenAPI)

## 🧪 Como rodar os testes

A aplicação utiliza Testcontainers para facilitar testes de integração com o PostgreSQL real. Para rodar todos os testes, execute:

```bash
mvn clean test
```

## 🔒 Variáveis de Ambiente

As principais variáveis de configuração da aplicação já se encontram no arquivo `docker-compose.yml`, porém, podem ser configuradas localmente para fins de desenvolvimento:

| Variável | Descrição |
| --- | --- |
| `DB_HOST` | Host do banco PostgreSQL (ex: `localhost` ou `postgres`) |
| `DB_PORT` | Porta do banco PostgreSQL (ex: `5432`) |
| `DB_NAME` | Nome do banco de dados (ex: `sync_reserve`) |
| `DB_USERNAME` | Usuário do banco de dados |
| `DB_PASSWORD` | Senha do banco de dados |
| `REDIS_HOST` | Host do Redis |
| `REDIS_PORT` | Porta do Redis |
| `JWT_SECRET` | Chave secreta em Base64 para assinatura dos tokens JWT |
| `JWT_EXPIRATION` | Tempo de expiração do Token de Acesso em MS |
| `JWT_REFRESH_EXPIRATION` | Tempo de expiração do Refresh Token em MS |

## 📝 Licença

Desenvolvido para gestão corporativa de recursos.
