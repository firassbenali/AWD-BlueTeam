# Étape 1 : Node compile l'application Angular
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci --no-audit --no-fund
COPY . .
RUN npx ng build

# Étape 2 : nginx sert les fichiers compilés et relaie /api vers la Gateway
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/autoloc-web/browser /usr/share/nginx/html
EXPOSE 80
