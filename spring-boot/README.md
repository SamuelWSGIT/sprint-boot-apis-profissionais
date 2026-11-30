# API do HoraDeFocar

API REST em Spring Boot para persistir as missões do HoraDeFocar em PostgreSQL. A API usa os mesmos campos do front-end (`id`, `description`, `completed`) e fica disponível em `http://127.0.0.1:8080`. As portas da API e do banco ficam limitadas ao computador local.

## Executar com Docker

Requer Docker Desktop com Compose. Na pasta deste projeto:

```powershell
docker compose up --build -d
```

Swagger UI: <http://127.0.0.1:8080/swagger-ui.html>  
OpenAPI JSON: <http://127.0.0.1:8080/api-docs>

Para parar sem apagar os dados: `docker compose down`. Para apagar também o banco, use `docker compose down -v`.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/missoes` | Lista missões em ordem de criação |
| GET | `/api/missoes/{id}` | Busca uma missão |
| POST | `/api/missoes` | Cria uma missão pendente (`{"description":"Estudar Java"}`) |
| PUT | `/api/missoes/{id}` | Atualiza (`{"description":"Estudar Java","completed":true}`) |
| DELETE | `/api/missoes/{id}` | Exclui uma missão |
| DELETE | `/api/missoes/concluidas` | Exclui concluídas e retorna `{"removidas":1}` |
| DELETE | `/api/missoes` | Exclui todas as missões |

Campos de descrição vazios ou maiores que 200 caracteres são rejeitados com HTTP 400; IDs inexistentes retornam HTTP 404. Criação retorna HTTP 201 e exclusões individuais retornam HTTP 204.

## Configuração

As variáveis podem ser definidas em um arquivo `.env` (não versionado):

```dotenv
POSTGRES_DB=horadefocar
POSTGRES_USER=horadefocar
POSTGRES_PASSWORD=defina-uma-senha-local
POSTGRES_PORT=5432
API_PORT=8080
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://127.0.0.1:5173,https://hora-de-focar.vercel.app
```

O banco e a API também aceitam as configurações padrão do `application.yml`. Por padrão, o CORS permite os endereços locais do Vite e `https://hora-de-focar.vercel.app`, para que cada visitante possa conectar o front-end publicado à API iniciada no próprio computador. O navegador pode exigir que a pessoa permita o acesso do site à rede local. Se o front-end estiver em outro domínio, inclua-o em `CORS_ALLOWED_ORIGINS`.

Sem autenticação, a API foi projetada para uso local; não a exponha publicamente sem antes integrar autenticação e autorização.

## Desenvolvimento e testes

Requer JDK 25 e Maven 3.9+. O build Docker usa Maven 3.10.2 e Eclipse Temurin 25. Execute `mvn test` e `mvn package` para testar e empacotar. Os testes unitários cobrem criação, atualização, erro de recurso ausente e exclusão em lote.

Organização: `missao` contém controlador, serviço e repositório; `missao.dto` contém os contratos HTTP; `config` mantém configuração de segurança e CORS; `db/migration` guarda migrações versionadas do Flyway. O Hibernate valida o schema gerenciado por migrações, sem alterá-lo automaticamente. A entidade JPA não é exposta diretamente na API.
