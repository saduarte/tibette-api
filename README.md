# Tibette Archive — API Back-end

API REST em Java 21 + Spring Boot 3 para o Tibette Archive.

## Stack

- **Java 21** (LTS)
- **Spring Boot 3.2**
- **Spring Security + OAuth2** (login com Google)
- **Spring Data JPA + PostgreSQL**
- **Lombok** (menos boilerplate)

---

## Pré-requisitos

- Java 21 instalado ([Temurin/Adoptium](https://adoptium.net/))
- Maven 3.9+
- PostgreSQL rodando localmente (ou Docker)
- Conta no [Google Cloud Console](https://console.cloud.google.com/) para OAuth2

---

## Setup local

### 1. PostgreSQL

```sql
CREATE DATABASE tibette_db;
CREATE USER tibette WITH PASSWORD 'tibette';
GRANT ALL PRIVILEGES ON DATABASE tibette_db TO tibette;
```

Ou com Docker:
```bash
docker run -d \
  --name tibette-postgres \
  -e POSTGRES_DB=tibette_db \
  -e POSTGRES_USER=tibette \
  -e POSTGRES_PASSWORD=tibette \
  -p 5432:5432 \
  postgres:16
```

### 2. Google OAuth2

1. Acesse [console.cloud.google.com](https://console.cloud.google.com/)
2. Crie um projeto (ex: "Tibette Archive")
3. Vá em **APIs & Services > Credentials**
4. Crie uma **OAuth 2.0 Client ID** do tipo "Web application"
5. Em "Authorized redirect URIs", adicione:
   - `http://localhost:8080/login/oauth2/code/google` (dev)
   - `https://sua-api.onrender.com/login/oauth2/code/google` (produção)
6. Copie o **Client ID** e **Client Secret**

### 3. Variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto (nunca commite esse arquivo!):

```env
DB_USERNAME=tibette
DB_PASSWORD=tibette
GOOGLE_CLIENT_ID=seu-client-id.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=seu-client-secret
MODERATOR_EMAIL=seuemail@gmail.com
FRONTEND_URL=http://localhost:3000
JWT_SECRET=uma-string-longa-e-aleatoria-com-pelo-menos-32-caracteres
```

No IntelliJ: **Run > Edit Configurations > Environment Variables** — adicione as variáveis lá.

### 4. Rodar

```bash
mvn spring-boot:run
```

A API estará em `http://localhost:8080`

---

## Endpoints principais

### Públicos (sem autenticação)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/fanfics` | Lista fanfics aprovadas |
| GET | `/api/fanfics?query=tibette` | Busca por título/autora |
| GET | `/api/fanfics?tag=angst` | Filtra por tag |
| GET | `/api/fanfics/{id}` | Detalhe de uma fic |
| POST | `/api/fanfics/submit` | Submeter uma fic |
| GET | `/api/authors` | Lista autoras |
| GET | `/api/prompts` | Lista prompts |
| POST | `/api/prompts` | Postar um prompt |

### Autenticação
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/oauth2/authorization/google` | Inicia login com Google |
| GET | `/api/auth/me` | Dados do usuário logado |

### Moderação (só MODERATOR)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/fanfics/moderation/pending` | Fila de fics pendentes |
| PATCH | `/api/fanfics/moderation/{id}` | Aprovar ou rejeitar fic |

---

## Estrutura do projeto

```
src/main/java/com/tibette/api/
├── TinetteApiApplication.java   # main
├── config/
│   └── SecurityConfig.java      # CORS, OAuth2, permissões
├── controller/
│   ├── AuthController.java      # login, /me
│   └── FanficController.java    # CRUD fanfics + moderação
├── dto/
│   └── FanficDTO.java           # records de request/response
├── entity/
│   ├── User.java                # usuários do sistema
│   ├── Author.java              # autoras de fanfics
│   ├── Fanfic.java              # fanfics (coração do sistema)
│   └── Prompt.java              # prompt board
├── enums/
│   ├── FicStatus.java           # PENDING, APPROVED, REJECTED
│   └── UserRole.java            # MODERATOR, AUTHOR, READER
└── repository/
    ├── UserRepository.java
    ├── AuthorRepository.java
    ├── FanficRepository.java
    └── PromptRepository.java
```

---

## Próximos passos

- [ ] Implementar geração de JWT no AuthController
- [ ] Criar AuthorController e PromptController
- [ ] Adicionar tratamento global de erros (`@ControllerAdvice`)
- [ ] Adicionar Flyway para versionamento do banco
- [ ] Deploy no Railway ou Render
- [ ] Conectar o front-end Next.js à API
