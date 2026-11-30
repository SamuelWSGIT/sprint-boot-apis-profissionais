# Back-end do HoraDeFocar

API REST em Spring Boot que salva as missões do HoraDeFocar em PostgreSQL. O front-end envia e recebe missões com os campos `id`, `description` e `completed`.

## Executar na sua máquina

Você não precisa instalar Java ou Maven para usar o back-end. O Docker monta a API e inicia o PostgreSQL.

### Pré-requisitos

- Windows com Docker Desktop instalado e aberto. Aguarde até o Docker indicar que está em execução.
- Os projetos HoraDeFocar e `spring-boot` disponíveis na sua máquina.
- As portas locais `8080` (API) e `5432` (PostgreSQL) livres.

### 1. Iniciar a API e o banco

Abra o PowerShell na pasta deste projeto, a pasta que contém `compose.yaml`, e execute:

```powershell
docker compose up --build -d
```

Na primeira execução, o Docker baixa as imagens e compila a API; isso pode levar alguns minutos. O PostgreSQL e a API iniciam juntos. A API aplica as migrações do banco automaticamente.

Confirme se os dois serviços estão funcionando:

```powershell
docker compose ps
```

O serviço `postgres` deve aparecer como `healthy` e `api` como `running`. Consulte a documentação e teste os endpoints em <http://127.0.0.1:8080/swagger-ui.html>. A URL base da API é <http://127.0.0.1:8080>.

### 2. Iniciar o front-end local

Em outro terminal, abra a pasta `react-fokus` dentro do projeto HoraDeFocar. Instale as dependências e inicie o Vite:

```powershell
npm install
npm run dev
```

Abra o endereço informado pelo Vite, normalmente <http://localhost:5173>. O front-end já usa `http://127.0.0.1:8080/api/missoes` por padrão; não é necessário alterar código nem configurar `.env.local` para desenvolvimento local. O CORS da API permite as origens locais do Vite.

As missões criadas, editadas, concluídas e excluídas no front-end serão enviadas à API e persistidas no PostgreSQL. O front-end mantém também um espelho local e, se a API estiver indisponível, muda para o `localStorage` do navegador. Para garantir a persistência no banco, confira se os dois contêineres continuam ativos.

### Usar o front-end publicado com a API deste computador

Também é possível abrir o front-end publicado na Vercel enquanto a API roda localmente. Inicie os contêineres conforme o passo 1 e então abra o site da Vercel nesse mesmo computador. Para o navegador, `127.0.0.1` é o computador que está acessando o site. A API não fica hospedada publicamente e cada visitante usa a própria instalação e o próprio banco local.

Se o navegador solicitar permissão para o site acessar a rede local, permita para que as missões possam chegar à API. O front-end usa o `localStorage` se não conseguir conectar. O Compose já permite o domínio `https://hora-de-focar.vercel.app` no CORS.

### Parar e preservar os dados

Pare os contêineres sem apagar o banco:

```powershell
docker compose down
```

Para iniciar de novo depois, use `docker compose up -d`. Os dados permanecem no volume Docker `postgres_data`. Para apagar também o banco e todas as missões, execute:

```powershell
docker compose down -v
```

### Diagnóstico rápido

- **A API não inicia:** veja os logs com `docker compose logs -f api`.
- **O banco não fica saudável:** veja os logs com `docker compose logs -f postgres`.
- **Porta já em uso:** altere `API_PORT` ou `POSTGRES_PORT` no arquivo `.env` nesta pasta. Se alterar `API_PORT`, atualize também `VITE_TASKS_API_URL` no `.env.local` do front-end.
- **O site usa salvamento local:** verifique `docker compose ps`, confirme o endereço `http://127.0.0.1:8080/api/missoes` e, no caso do site da Vercel, confira a permissão de acesso à rede local do navegador.

## Documentação da API

- Swagger UI: <http://127.0.0.1:8080/swagger-ui.html>
- OpenAPI JSON: <http://127.0.0.1:8080/api-docs>

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/missoes` | Lista as missões em ordem de criação |
| GET | `/api/missoes/{id}` | Busca uma missão pelo ID |
| POST | `/api/missoes` | Cria uma missão pendente, por exemplo `{"description":"Estudar Java"}` |
| PUT | `/api/missoes/{id}` | Atualiza a missão, por exemplo `{"description":"Estudar Java","completed":true}` |
| DELETE | `/api/missoes/{id}` | Exclui uma missão |
| DELETE | `/api/missoes/concluidas` | Exclui missões concluídas e retorna a quantidade removida |
| DELETE | `/api/missoes` | Exclui todas as missões |

Descrições vazias ou com mais de 200 caracteres retornam HTTP 400. IDs inexistentes retornam HTTP 404. Criações retornam HTTP 201 e exclusões individuais retornam HTTP 204.

## Configuração local opcional

O Compose usa valores padrão adequados para desenvolvimento local. Para personalizar portas, banco ou origens CORS, crie um arquivo `.env` nesta pasta:

```dotenv
POSTGRES_DB=horadefocar
POSTGRES_USER=horadefocar
POSTGRES_PASSWORD=escolha-uma-senha-local
POSTGRES_PORT=5432
API_PORT=8080
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://127.0.0.1:5173,https://hora-de-focar.vercel.app
```

O serviço está vinculado a `127.0.0.1` para acesso somente por este computador. Esta configuração não oferece autenticação; mantenha a API em ambiente local e não a exponha diretamente à internet.

## Testes e organização

Para desenvolvimento Java fora do Docker, são necessários JDK 25 e Maven 3.9 ou superior. Execute `mvn test` para os testes unitários. O Docker compila com Maven 3.10.2 e Eclipse Temurin 25.

O código está organizado em camadas: `missao` contém controlador, serviço e repositório; `missao.dto` define os contratos HTTP; `config` contém CORS e segurança; `db/migration` contém as migrações versionadas do Flyway. A API não expõe diretamente a entidade JPA.
