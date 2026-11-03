# clientes

Sistema de gestão de clientes com API Spring Boot (Java 25, JWT, JPA/PostgreSQL) e frontend Angular — cadastro, autenticação, serviços prestados e relatórios.

## Estrutura

- `clientes-api` — backend Spring Boot
- `clientes-app` — frontend Angular

## Backend (`clientes-api`)

```powershell
cd clientes-api
copy .env.example .env
# edite o .env com suas credenciais locais
mvn spring-boot:run
```

Requisitos: JDK 25, Maven, PostgreSQL.

## Frontend (`clientes-app`)

```powershell
cd clientes-app
npm install
npm start
```

App em `http://localhost:4200` (API padrão em `http://localhost:8080`).

## Segurança

Não versionar `.env`, senhas, API keys ou JWT secrets. Use `.env.example` como modelo e variáveis de ambiente em produção.
