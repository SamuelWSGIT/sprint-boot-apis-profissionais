# Hermex API

Back-end REST da locadora Hermex: contas com JWT, frota persistida no PostgreSQL e reservas com proteção contra datas conflitantes. A implementação está neste repositório `hermexDB`; o site publicado da interface é <https://locadora-de-veiculos-omega.vercel.app/>.

## Versões

- Java 25 (instalado no dispositivo)
- Spring Boot 4.2.0
- PostgreSQL 18
- Springdoc OpenAPI 3.2.1
- Maven 3.9.12 no estágio de build do Docker

## Executar

Requer Docker Desktop e Docker Compose. Na raiz deste repositório:

```powershell
Copy-Item .env.example .env
docker compose up --build -d
docker compose ps
```

A API responde em `http://localhost:8080`; Swagger UI em `http://localhost:8080/swagger-ui.html`; OpenAPI JSON em `http://localhost:8080/v3/api-docs`; status em `http://localhost:8080/actuator/health`.

O catálogo e o esquema são instalados pela migração versionada do Flyway na primeira execução. Os dados ficam no volume nomeado `hermex_postgres_data`. Para encerrar mantendo os dados: `docker compose down`. Para apagar também o banco local: `docker compose down -v`.

As credenciais e o segredo predefinidos no `.env.example` servem somente para desenvolvimento local. Antes de publicar a API, defina senhas novas e gere um segredo de pelo menos 32 bytes aleatórios codificado em Base64. Por exemplo, em PowerShell:

```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
```

Configure `POSTGRES_PASSWORD`, `JWT_SECRET_BASE64`, `JWT_TTL_SECONDS` e `CORS_ALLOWED_ORIGINS` na plataforma que hospeda a API. Em produção, `CORS_ALLOWED_ORIGINS` deve conter somente a origem real do front-end. Configure também o front-end para usar a URL HTTPS pública da API; `localhost` só funciona quando navegador e API estão na mesma máquina.

## Endpoints v1

| Método | Caminho | Acesso | Finalidade |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Público | Cria conta e entrega token |
| `POST` | `/api/v1/auth/login` | Público | Autentica e entrega token |
| `GET` | `/api/v1/auth/me` | JWT | Lê a própria conta |
| `PUT` | `/api/v1/auth/me` | JWT | Atualiza nome e e-mail próprios |
| `PATCH` | `/api/v1/auth/me/password` | JWT | Altera a senha após confirmar a senha atual |
| `DELETE` | `/api/v1/auth/me` | JWT | Remove a própria conta e suas reservas |
| `GET` | `/api/v1/vehicles` | Público | Lista veículos ativos |
| `GET` | `/api/v1/vehicles/{id}` | Público | Consulta veículo por ID do catálogo Hermex |
| `GET` | `/api/v1/reservations` | JWT | Lista reservas do usuário atual |
| `POST` | `/api/v1/reservations` | JWT | Cria reserva |
| `GET` | `/api/v1/reservations/{id}` | JWT | Consulta reserva própria |
| `PUT` | `/api/v1/reservations/{id}` | JWT | Altera reserva própria |
| `DELETE` | `/api/v1/reservations/{id}` | JWT | Cancela reserva própria |

Após `register`/`login`, use `Authorization: Bearer <accessToken>`. A API não aceita no corpo de reserva usuário, preço, diárias, total ou status: calcula esses valores no servidor com dados do PostgreSQL. Os códigos de veículo e campos do catálogo correspondem ao conjunto atual do front-end; o Flyway grava uma cópia inicial no banco.

Um pedido de reserva usa `vehicleId`, `pickupLocation`, `returnLocation`, `pickupDate`, `returnDate`, opcionalmente `pickupTime`/`returnTime`, e `protection` (`none`, `basic`, `standard` ou `advanced`). Datas usam `YYYY-MM-DD` e intervalos são semiabertos: a devolução ocorre no dia em que o carro pode ser alugado novamente.

## Prevenção de conflito

Cada criação e edição começa uma transação e bloqueia a linha do veículo com `SELECT … FOR UPDATE`. Só então consulta o intervalo `[retirada, devolução)` contra reservas `CONFIRMED` e grava a nova reserva. Assim, duas requisições simultâneas para o mesmo carro são serializadas no PostgreSQL; a segunda recebe `409 Conflict` quando os períodos se sobrepõem. Reservas canceladas não ocupam o calendário. As datas também são protegidas por restrição `CHECK`, enquanto cada usuário acessa apenas seus próprios registros.

## Contrato para ligar a interface

O site publicado deve consultar este contrato em [FRONTEND_API_CONTRACT.md](FRONTEND_API_CONTRACT.md). A integração usa a API como fonte de verdade e mantém somente rascunhos locais quando há falha de rede. O cliente envia o cabeçalho Bearer às rotas privadas e, ao enviar reserva, omite `days` calculado no navegador; usa `days`, `vehiclePricePerDay`, `protectionPricePerDay` e `total` devolvidos pelo servidor. O catálogo passa a vir de `GET /api/v1/vehicles`.

Origem CORS liberada por padrão: `https://locadora-de-veiculos-omega.vercel.app` e os endereços locais de Vite. O front-end precisa estar configurado para a URL de API onde este contêiner for publicado. O serviço de hospedagem da Vercel do front-end não inicia o banco nem publica este contêiner.

## Testes

Os testes unitários da regra de reserva estão em `src/test`. O Dockerfile executa `mvn test` antes de empacotar a aplicação. Para executá-los sem Docker, instale Maven 3.6.3+ e rode `mvn test` usando Java 25.
