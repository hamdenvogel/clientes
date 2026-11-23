# Angular 9 estático no Cloud Run (nginx)
FROM node:14-bullseye-slim AS build
WORKDIR /app
COPY package.json package-lock.json ./
# Alpine/npm ci quebra em optional deps (fsevents); install é mais tolerante no Debian.
RUN npm install --legacy-peer-deps --no-optional
COPY . .

# URL da API injetada no build (equivalente ao NEXT_PUBLIC_* do Next)
ARG API_URL_BASE=https://clientes-api-649100031966.us-central1.run.app
ENV API_URL_BASE=$API_URL_BASE
RUN sed -i "s|apiURLBase: '.*'|apiURLBase: '${API_URL_BASE}'|" src/environments/environment.prod.ts \
	&& npm run build -- --prod

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/clientes-app /usr/share/nginx/html

# Cloud Run injeta PORT; nginx escuta 8080 por padrão neste conf
EXPOSE 8080
CMD ["nginx", "-g", "daemon off;"]
