FROM node:20-alpine AS build
WORKDIR /app
COPY package.json .
RUN npm install
COPY . .
# Baked in at build time since Vite inlines env vars into the static bundle.
ARG VITE_AUTH_API_URL=http://localhost:8081/api/auth
ARG VITE_VOTE_API_URL=http://localhost:8082/api
ENV VITE_AUTH_API_URL=$VITE_AUTH_API_URL
ENV VITE_VOTE_API_URL=$VITE_VOTE_API_URL
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
