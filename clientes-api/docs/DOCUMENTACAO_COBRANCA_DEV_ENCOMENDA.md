# Cobrança (Boleto + PIX) na Encomenda — Projeto Clientes

## 1. Objetivo da demanda

Implementar, **somente no projeto `clientes`**, um fluxo de pagamento em modo desenvolvimento ligado ao fechamento da encomenda:

1. Quando a encomenda é fechada via **`POST /api/entregas/fechar-encomenda`** (tipo de entrega definido), o backend gera uma **cobrança**.
2. A cobrança nasce como **`PENDENTE`** e já traz:
   - **Boleto** (linha digitável + código de barras + PDF)
   - **PIX** (payload EMV “copia e cola” + QR Code PNG)
3. No frontend, o usuário visualiza boleto e PIX.
4. O botão **Pagar com boleto/PIX** marca a cobrança como **`PAGA`**.

---

## 2. Escopo

| Incluído | Fora de escopo |
|---|---|
| Projeto `clientes` (API + Angular) | Projeto `vendas` |
| Status `FECHADA` na encomenda | Gateway bancário externo |
| Tabela `meusservicos.cobranca` | Registro CNAB |
| Geração local boleto + PIX QR | Webhook de confirmação externa |
| Confirmação PENDENTE → PAGA | Estorno, split, antifraude |

---

## 3. Fluxo de negócio

```
Encomenda (ABERTA → …)
        │
        ▼  Modal: tipo de entrega
   POST /api/entregas/fechar-encomenda
        │
        ▼
   Status = FECHADA + Entrega criada
        │
        ▼
   CobrancaService.gerarParaEncomendaFechada(encomenda, frete)
        │
        ▼
   cobranca.status = PENDENTE
   + valor_itens + valor_frete + valor
   + linha_digitavel / codigo_barras
   + pix_payload / pix_tx_id
        │
        ▼
   Frontend exibe boleto + QR PIX
        │
        ▼  POST /api/cobrancas/{id}/confirmar-pagamento { "meio": "BOLETO"|"PIX" }
   cobranca.status = PAGA
   + meio_pagamento + pago_em
```

Regras importantes:

- Cobrança só após **definir a entrega** (não regenera se já existir).
- `valor` = total dos itens + frete (frete 0 na retirada na loja).
- Exige total da cobrança **> 0**.
- Uma encomenda tem **no máximo uma** cobrança (`UNIQUE encomenda_id`).
- Ver também `DOCUMENTACAO_ENTREGA_DEV_ENCOMENDA.md`.

---

## 4. Banco de dados (DDL obrigatório)

Arquivo: `clientes-api/docs/DDL_COBRANCA_DEV_POSTGRES.sql`

O projeto usa `ddl-auto=none`. **É necessário executar o script no PostgreSQL** antes de testar.

O script:

1. Atualiza o `CHECK` de `meusservicos.encomenda.status` incluindo `FECHADA`.
2. Cria `meusservicos.cobranca` com FKs para encomenda e cliente.
3. Cria índices por cliente, status e vencimento.

Campos principais da cobrança:

| Coluna | Uso |
|---|---|
| `encomenda_id` | Vínculo 1:1 com a encomenda |
| `cliente_id` | Cliente da encomenda |
| `valor` | Total (itens + frete) no fechamento |
| `valor_itens` / `valor_frete` | Detalhamento da fatura |
| `vencimento` | Hoje + `payments.dev.vencimento-dias` (default 3) |
| `status` | `PENDENTE` / `PAGA` / `CANCELADA` |
| `linha_digitavel` / `codigo_barras` | Boleto |
| `pix_payload` / `pix_tx_id` | PIX |
| `meio_pagamento` | `BOLETO` ou `PIX` após confirmação |
| `pago_em` | Timestamp do pagamento |

---

## 5. Backend — o que foi implementado

### 5.1 Enums

- `StatusEncomenda.FECHADA`
- `StatusCobranca` → `PENDENTE`, `PAGA`, `CANCELADA`
- `MeioPagamento` → `BOLETO`, `PIX`

### 5.2 Entidade e repositório

- `model.entity.Cobranca` → schema `meusservicos`, tabela `cobranca`
- `CobrancaRepository` → `findByEncomendaId`, listagens por cliente/criação

### 5.3 Geradores (pacote `service.payment`)

| Classe | Responsabilidade |
|---|---|
| `DevPixEmvBuilder` | Monta payload EMV PIX (copia e cola) para QR |
| `DevBoletoBuilder` | Monta código de barras / linha digitável formatados |
| `DevBarcodeImageService` | PNG do QR (ZXing) e do código de barras Code128 |

Dependências usadas: **ZXing** (QR/barcode) e **iText** já existente no `pom.xml` (PDF do boleto).

### 5.4 Serviço

`CobrancaService` / `CobrancaServiceImpl`:

- `gerarParaEncomendaFechada(Encomenda, frete)` — cria cobrança PENDENTE
- `obterPorId` / `obterPorEncomenda` / `obterTodos`
- `confirmarPagamento(id, meio)` — PENDENTE → PAGA
- `gerarPixQrPng` / `gerarBoletoBarcodePng` / `gerarBoletoPdf`

### 5.5 Fechamento da encomenda

Cobrança é gerada em `EntregaServiceImpl.fecharEncomendaComEntrega` após criar a entrega.
`PUT /api/encomendas/{id}/status` com `FECHADA` sem entrega é rejeitado.

### 5.6 API REST — `/api/cobrancas`

| Método | Endpoint | Função |
|---|---|---|
| GET | `/api/cobrancas` | Lista cobranças |
| GET | `/api/cobrancas/{id}` | Detalhe |
| GET | `/api/cobrancas/por-encomenda/{encomendaId}` | Cobrança da encomenda |
| POST | `/api/cobrancas/{id}/confirmar-pagamento` | Body `{ "meio": "BOLETO" \| "PIX" }` |
| GET | `/api/cobrancas/{id}/pix-qrcode` | PNG do QR PIX |
| GET | `/api/cobrancas/{id}/boleto-barcode` | PNG do código de barras |
| GET | `/api/cobrancas/{id}/boleto.pdf?download=` | PDF do boleto |

Segurança: mesmas authorities das demais APIs (`ROLE_USER` / `MODERATOR` / `ADMIN`), rota em `WebSecurityConfig` via `/api/cobrancas/**`.

### 5.7 Configuração

Presente em `application-dev.properties` e `application-prod.properties`:

```properties
payments.dev.enabled=true
payments.dev.pix-key=...
payments.dev.beneficiario-nome=...
payments.dev.beneficiario-cidade=...
payments.dev.vencimento-dias=3
```

---

## 6. Frontend — o que foi implementado

### 6.1 Modelo e service

- `clientes-app/src/app/cobranca/cobranca.ts` — tipos `Cobranca`, status e labels
- `clientes-app/src/app/cobranca.service.ts` — chamadas HTTP (JSON + blobs)

### 6.2 Status na encomenda

`FECHADA` incluído em `STATUS_ENCOMENDA_OPCOES` (lista e filtros). No form, `FECHADA` é omitido (fechamento via modal de entrega).

### 6.3 Tela Admin — Encomendas (`encomenda-lista`)

- Trocar status para **Fechada** abre o modal de tipo de entrega; em seguida gera cobrança.
- Botões **Entrega** e **Pagar** / **Ver cobrança**.
- Painel mostra:
  - status da cobrança (Pendente/Paga)
  - detalhe itens + frete + total
  - boleto (imagem + linha digitável + copiar + PDF + **Pagar com boleto**)
  - PIX (QR + copia e cola + **Pagar com PIX**)

Imagens (QR/barcode) via `HttpClient` com `responseType: 'blob'` e `DomSanitizer`.

---

## 7. Como testar (passo a passo)

1. **Rodar o DDL** `DDL_COBRANCA_DEV_POSTGRES.sql` e `DDL_ENTREGA_DEV_POSTGRES.sql` no banco `meusservicos`.
2. Subir a API (`clientes-api`) e o Angular (`clientes-app`).
3. Criar ou editar uma encomenda com itens e total > 0.
4. Em **Encomendas**, alterar o status para **Fechada** e escolher o tipo de entrega.
5. Confirmar alerta de cobrança gerada e o painel com boleto + PIX.
6. Clicar em **Pagar com PIX** ou **Pagar com boleto** → status da cobrança vira **Paga**.

Erros comuns:

| Sintoma | Causa provável |
|---|---|
| Falha ao fechar | DDL não aplicado ou tipo de entrega não definido |
| “Cobrança não encontrada” | Total zerado ou falha na geração |
| QR/imagem não aparece | Token/interceptor ou endpoint 401/404 |

---

## 8. Arquivos principais

### Backend

- `docs/DDL_COBRANCA_DEV_POSTGRES.sql`
- `enums/StatusEncomenda.java`, `StatusCobranca.java`, `MeioPagamento.java`
- `model/entity/Cobranca.java`, `model/repository/CobrancaRepository.java`
- `service/CobrancaService.java`, `service/impl/CobrancaServiceImpl.java`
- `service/payment/DevPixEmvBuilder.java`, `DevBoletoBuilder.java`, `DevBarcodeImageService.java`
- `rest/CobrancaController.java`, `rest/dto/CobrancaDTO.java`
- `service/impl/EntregaServiceImpl.java` (fechamento + cobrança)
- `config/WebSecurityConfig.java`, `util/Messages.java`

### Frontend

- `cobranca/cobranca.ts`, `cobranca.service.ts`
- `encomenda/encomenda.ts` (status FECHADA)
- `encomenda-lista/*` (modal entrega + painel de pagamento)

---

## 9. Próximas evoluções sugeridas (não feitas)

1. Cancelar cobrança ao cancelar encomenda.
2. Listagem admin dedicada de cobranças.
3. Integrar PSP externo (Asaas, Mercado Pago, etc.) mantendo a mesma API interna.
4. Replicar o padrão no projeto `vendas`, se desejado.
