# Guia: redeploy Clientes na Google Cloud Run

Projeto GCP: `hvogel-filepack` · Região: `us-central1` · Banco: **externo** (DBaaS, schema `meusservicos`)

| Serviço | URL |
|---------|-----|
| Front (`clientes-app`) | https://clientes-app-649100031966.us-central1.run.app |
| API (`clientes-api`) | https://clientes-api-649100031966.us-central1.run.app |

Segredos ficam só locais: `.env_production`, `clientes-api/.env.cloudrun.yaml` (**não** commitados).

---

## 1) Alterou a API (`clientes-api`)

No terminal (CMD/PowerShell):

```bat
cd /d C:\Hamden\Sistemas\Backend\hvogel\projects\clientes\clientes-api
gcloud config set project hvogel-filepack
```

O `gcloud config set project hvogel-filepack` só precisa se o gcloud estiver apontando para outro projeto. Para conferir:

```bat
gcloud config get-value project
```

Deploy com código + env:

```bat
gcloud run deploy clientes-api --source . --region us-central1 --env-vars-file=.env.cloudrun.yaml
```

O `.env.cloudrun.yaml` precisa existir nessa pasta (não vai pro Git). Se **só** mudou variável de ambiente (sem código):

```bat
gcloud run services update clientes-api --region us-central1 --env-vars-file=.env.cloudrun.yaml
```

---

## 2) Alterou o front (`clientes-app`)

```bat
cd /d C:\Hamden\Sistemas\Backend\hvogel\projects\clientes\clientes-app
gcloud config set project hvogel-filepack
gcloud run deploy clientes-app --source . --region us-central1 --set-build-env-vars=API_URL_BASE=https://clientes-api-649100031966.us-central1.run.app
```

> No Angular a URL da API entra no **build** (`API_URL_BASE` → `environment.prod.ts`). Sem esse build-arg o front continua apontando para URL antiga/errada.

---

## 3) Ordem recomendada (1ª vez ou mudança grande)

1. Deploy da **API**
2. Deploy do **front** com `API_URL_BASE` = URL da API
3. Atualizar `CORS_ALLOWED_ORIGINS` no `.env.cloudrun.yaml` com a URL do front e rodar o `services update` da API

---

## 4) Logs / console

```bat
gcloud logging read "resource.type=cloud_run_revision AND resource.labels.service_name=clientes-api" --project=hvogel-filepack --limit=40
```

Console: https://console.cloud.google.com/run?project=hvogel-filepack

---

## 5) Local

**API:**

```bat
cd C:\Hamden\Sistemas\Backend\hvogel\projects\clientes\clientes-api
mvn spring-boot:run
```

**Front:**

```bat
cd C:\Hamden\Sistemas\Backend\hvogel\projects\clientes\clientes-app
npm start
```

→ http://localhost:4200 (API local em http://localhost:8080)
