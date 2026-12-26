FROM node:26.13.1-slim

RUN apt-get update && apt-get install -yq curl

WORKDIR /app
COPY package.json package-lock.json /app/
RUN npm ci

COPY app.js /app/

CMD ["node", "app.js"]