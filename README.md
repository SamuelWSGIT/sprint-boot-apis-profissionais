# HoraDeFocar — API de missões

Este repositório contém o back-end do **HoraDeFocar**, aplicação web de foco baseada na técnica Pomodoro. A API REST permite que o front-end `react-fokus` cadastre, edite, conclua, liste e remova missões. Os registros são persistidos em PostgreSQL.

O front-end também inclui timer com modos de foco, pausa curta e pausa longa, durações personalizáveis, trilha sonora opcional e armazenamento local para as configurações do timer. Consulte o [repositório HoraDeFocar](https://github.com/SamuelWSGIT/HoraDeFocar) para conhecer e executar a interface.

## Back-end

O projeto atual da API fica na pasta [`spring-boot/`](./spring-boot/). Ele usa Java 25, Spring Boot, Spring Data JPA, Bean Validation, Spring Security com CORS configurável, Flyway e PostgreSQL. As migrações são aplicadas automaticamente quando a API inicia.

### Executar com Docker

Requisitos: Windows com Docker Desktop instalado e em execução, e as portas `8080` e `5432` livres.

No PowerShell, a partir da raiz deste repositório:

```powershell
Set-Location spring-boot
docker compose up --build -d
```

O Compose inicia a API e o PostgreSQL. Confira os serviços com `docker compose ps`; o PostgreSQL deve ficar `healthy` e a API `running`. A documentação interativa fica em <http://127.0.0.1:8080/swagger-ui.html>, e a URL base é <http://127.0.0.1:8080>.

Para parar os serviços e preservar os dados:

```powershell
docker compose down
```

Os dados ficam no volume Docker `postgres_data`. Para apagar também o banco e todas as missões:

```powershell
docker compose down -v
```

### Executar sem Docker

É necessário JDK 25, Maven 3.9 ou superior e PostgreSQL acessível em `localhost:5432`, com banco, usuário e senha `horadefocar`. Na pasta `spring-boot`, execute:

```powershell
mvn spring-boot:run
```

Para executar os testes unitários, use `mvn test` nessa mesma pasta.

### Configuração opcional

O Compose usa os valores padrão abaixo. Para personalizar, crie um arquivo `.env` dentro de `spring-boot/`:

```dotenv
POSTGRES_DB=horadefocar
POSTGRES_USER=horadefocar
POSTGRES_PASSWORD=escolha-uma-senha-local
POSTGRES_PORT=5432
API_PORT=8080
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://127.0.0.1:5173,https://hora-de-focar.vercel.app
```

| Variável | Padrão | Uso |
| --- | --- | --- |
| `POSTGRES_DB` | `horadefocar` | Banco PostgreSQL criado pelo Compose |
| `POSTGRES_USER` | `horadefocar` | Usuário PostgreSQL |
| `POSTGRES_PASSWORD` | `horadefocar` | Senha PostgreSQL |
| `POSTGRES_PORT` | `5432` | Porta local do PostgreSQL |
| `API_PORT` | `8080` | Porta local da API |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173,https://hora-de-focar.vercel.app` | Origens autorizadas a chamar a API |

O serviço é vinculado a `127.0.0.1`, para acesso pelo computador local. A API não possui autenticação; mantenha-a em ambiente local e não a exponha diretamente à internet.

## Integração com o front-end

O serviço `react-fokus/src/services/taskService.ts` usa, por padrão, `http://127.0.0.1:8080/api/missoes`. Para desenvolvimento local, inicie o Compose e execute os comandos abaixo dentro da pasta `react-fokus` do repositório HoraDeFocar:

```powershell
npm install
npm run dev
```

O Vite normalmente disponibiliza a aplicação em <http://localhost:5173>. A API permite por padrão as origens locais do Vite e o domínio publicado `https://hora-de-focar.vercel.app`.

Quando a API está disponível, as missões são persistidas no PostgreSQL. O front-end mantém uma cópia local e usa o `localStorage` do navegador como fallback se não conseguir carregar a API. As durações personalizadas do timer são sempre armazenadas localmente; elas não são sincronizadas com o banco nem entre dispositivos.

Se a porta da API for alterada, configure `VITE_TASKS_API_URL` no arquivo `.env.local` do front-end, por exemplo:

```dotenv
VITE_TASKS_API_URL=http://127.0.0.1:8081/api/missoes
```

Reinicie o Vite depois de alterar variáveis de ambiente. Para usar o site da Vercel com uma API local, o navegador precisa conseguir acessar a rede local e pode solicitar permissão para isso. Se não conectar, o front-end continua usando o armazenamento local do navegador.

## Endpoints

Swagger UI: <http://127.0.0.1:8080/swagger-ui.html>

OpenAPI JSON: <http://127.0.0.1:8080/api-docs>

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/missoes` | Lista missões em ordem de criação |
| `GET` | `/api/missoes/{id}` | Busca uma missão pelo ID |
| `POST` | `/api/missoes` | Cria uma missão pendente; recebe `{"description":"Estudar Java"}` |
| `PUT` | `/api/missoes/{id}` | Atualiza descrição e conclusão; recebe `{"description":"Estudar Java","completed":true}` |
| `DELETE` | `/api/missoes/{id}` | Exclui uma missão |
| `DELETE` | `/api/missoes/concluidas` | Exclui missões concluídas e retorna `{"removidas":N}` |
| `DELETE` | `/api/missoes` | Exclui todas as missões |

As respostas de missão seguem o formato `{"id":1,"description":"Estudar Java","completed":false}`. Descrições vazias ou acima de 200 caracteres retornam HTTP 400. IDs inexistentes retornam HTTP 404. A criação retorna HTTP 201 e a exclusão individual retorna HTTP 204.

## Organização do back-end

Dentro de `spring-boot/src/main/java/br/com/horadefocar/api/`, o pacote `missao` contém controlador, serviço, repositório, entidade e DTOs; `config` contém segurança e CORS. As migrações versionadas do banco estão em `spring-boot/src/main/resources/db/migration/`. A API não expõe diretamente a entidade JPA.
