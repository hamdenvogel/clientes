# Entrega + fechamento de encomenda — Projeto Clientes

## Objetivo

Ao fechar uma encomenda, o usuário **escolhe o tipo de entrega** antes de gerar a cobrança:

1. **Retirada na loja** — sem frete, sem iFood.
2. **Entrega no endereço** — frete calculado + rastreio iFood (mapa com moto).

Cobrança = `valor_itens` (total da encomenda) + `valor_frete`.

Escopo: somente o projeto `clientes` (API + Angular).

## Fluxo

```
Usuário seleciona status FECHADA na lista
        │
        ▼
   Modal: tipo de entrega
        │
        ▼
   POST /api/entregas/fechar-encomenda
        │
        ├─ cria meusservicos.entrega (1:1)
        ├─ calcula frete (0 na retirada)
        ├─ status encomenda = FECHADA
        └─ gera cobrança (itens + frete)
        │
        ▼
   Painéis na lista: Entrega (mapa) + Cobrança
```

`PUT /api/encomendas/{id}/status` com `FECHADA` **sem** entrega passa a ser rejeitado.

## DDL

Arquivo: `clientes-api/docs/DDL_ENTREGA_DEV_POSTGRES.sql`

Executar no PostgreSQL (`ddl-auto=none`).

## APIs

| Método | Path | Uso |
|--------|------|-----|
| POST | `/api/entregas/fechar-encomenda` | Fecha + cria entrega + cobrança |
| GET | `/api/entregas/por-encomenda/{id}` | Consulta + sincroniza rastreio |
| POST | `/api/entregas/{id}/avancar-rastreio` | Avança o rastreio manualmente |
| GET | `/api/entregas` | Lista |

Body do fechamento:

```json
{ "encomendaId": 12, "tipoEntrega": "ENTREGA_ENDERECO" }
```

## Status da entrega

- Retirada: `AGUARDANDO_RETIRADA` → `RETIRADA`
- Endereço: `AGUARDANDO_PARCEIRO` → `A_CAMINHO_LOJA` → `NO_LOCAL` → `A_CAMINHO_CLIENTE` → `ENTREGUE`

## Frontend

Lista de encomendas:

- Modal ao escolher **Fechada**
- Botão **Entrega** (painel com frete / mapa / timeline / ETA)
- Mapa com zoom na moto, animação suave e status ao vivo
- Cobrança exibe itens + frete + total

## Config Shipping (preparação)

Em `application-*.properties`:

```properties
ifood.shipping.enabled=false
ifood.shipping.loja-nome=Padaria Clientes Mais+
ifood.shipping.loja-lat=-23.550520
ifood.shipping.loja-lng=-46.633308
ifood.shipping.intervalo-rastreio-segundos=4
```

Com `enabled=false`, o rastreio local permanece ativo até existir conta/credenciais iFood.
