# Contrato para a integração do front-end Hermex

Base local: `http://localhost:8080/api/v1`. No Vite, configurar `VITE_API_URL=http://localhost:8080` e reiniciar o servidor de desenvolvimento. Em produção, definir `VITE_API_URL` com a URL HTTPS pública onde a API Docker for hospedada. A allowlist CORS já inclui `https://locadora-de-veiculos-omega.vercel.app`, `http://localhost:5173` e `http://127.0.0.1:5173`.

## Autenticação

- `POST /auth/register` recebe `{ "name": "Nome", "email": "email@exemplo.com", "password": "mínimo 8 caracteres" }`.
- `POST /auth/login` recebe `{ "email": "email@exemplo.com", "password": "senha" }`.
- Ambos respondem `{ "accessToken": "<JWT>", "tokenType": "Bearer", "expiresAt": "...", "user": { "id": "uuid", "name": "Nome", "email": "...", "createdAt": "..." } }`.
- `GET /auth/me`, `PUT /auth/me` e `PATCH /auth/me/password` exigem `Authorization: Bearer <accessToken>`.
- `PUT /auth/me` recebe `{ "name": "Nome", "email": "email@exemplo.com" }`; troca de senha: `{ "currentPassword": "...", "newPassword": "mínimo 8 caracteres" }`.
- Para exclusão de conta, `DELETE /auth/me` (204). O token expira em 15 minutos; ao receber 401, limpar a sessão e solicitar novo login.

## Veículos

- `GET /vehicles` devolve lista de `{ id, name, subtitle, category, passengers, luggage, transmission, pricePerDay, image }`.
- `GET /vehicles/{id}` consulta um item. Os IDs existentes na frota incluem `hb20`, `honda-city`, `renegade` e `fiat-mobi`.
- Buscar a frota da API em vez do array local; as imagens continuam servidas pelo front-end e o campo `image` mantém caminhos `/images/vehicles/...`.

## Reservas

Todos os endpoints exigem Bearer token. `GET /reservations` lista apenas as reservas da sessão atual; `GET /reservations/{uuid}` lê uma reserva própria; `POST /reservations` cria; `PUT /reservations/{uuid}` atualiza; `DELETE /reservations/{uuid}` cancela e responde 204.

Para `POST`/`PUT`, enviar somente os campos a seguir; enviar um objeto menor para não encaminhar `days`, preço ou total calculado pelo navegador:

```json
{
  "vehicleId": "hb20",
  "pickupLocation": "Aeroporto",
  "returnLocation": "Aeroporto",
  "pickupDate": "2027-01-10",
  "returnDate": "2027-01-12",
  "pickupTime": "10:00",
  "returnTime": "10:00",
  "protection": "basic"
}
```

Proteções permitidas: `none`, `basic`, `standard`, `advanced`. A resposta contém, além do que foi enviado: `id`, `vehicleName`, `days`, `vehiclePricePerDay`, `protectionPricePerDay`, `total`, `status` e `createdAt`. Usar esses valores para o resumo e a confirmação. Períodos são `[pickupDate, returnDate)`: dois aluguéis do mesmo veículo podem ser adjacentes no dia da devolução.

## Indisponibilidade da API e armazenamento local

Quando a API estiver inacessível por falha de rede/timeout, mostrar ao usuário: **“Falha ao conectar a API, os dados estarão sendo salvos no localstorage.”** Preservar formulários e rascunhos de reserva no `localStorage` para não perder o que já foi preenchido. O aviso deve deixar claro que esse conteúdo está neste navegador até haver conexão.

Só acionar esse fallback quando não houver resposta da API. Não converter respostas HTTP `400`, `401`, `404` ou `409` em sucesso local; exibir a validação, solicitar novo login ou informar conflito conforme o status. Reservas criadas sem servidor são rascunhos locais `offline`, nunca confirmações da locadora. Não sincronizar automaticamente quando a API voltar; quando o usuário pedir para reenviar, consultar a disponibilidade e manter conflitos pendentes para ele resolver.

Não guardar senha nem JWT em `localStorage` como parte do fallback. Uma sessão offline pode identificar a interface como modo local, mas não concede acesso às rotas protegidas da API; solicite autenticação novamente ao voltar a usar o servidor. O JWT da API fica em `sessionStorage` durante a aba atual e é removido quando a API responde 401. Nunca apresentar uma ação local como reserva confirmada pelo back-end.

## Erros e testes de fluxo

Erros seguem `application/problem+json`, com `title`, `status` e `detail`. Status esperados: `400` validação/datas, `401` token expirado ou credenciais incorretas, `404` veículo/reserva ausente, `409` conflito de datas ou e-mail cadastrado. Tratar `409` exibindo que o veículo acabou de ser reservado para o intervalo.

Fluxo sugerido: registrar conta → manter `accessToken` só na sessão em memória → carregar catálogo → submeter reserva com Bearer → conferir os valores retornados → listar reservas → tentar o mesmo veículo nas mesmas datas em outra sessão e exibir o `409` → cancelar e conferir que o intervalo foi liberado. Testar também API offline: exibir o aviso exato acima, manter os dados do formulário como rascunho local sem sincronização automática ao reconectar, e confirmar que credenciais inválidas e conflito `409` não criam cópias locais que aparentem sucesso.

Swagger local: `http://localhost:8080/swagger-ui.html`. Use o botão **Authorize** com o `accessToken` sem digitar `Bearer `; o Swagger monta o cabeçalho.
