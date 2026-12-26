FROM node:20-slim

WORKDIR /app

COPY backend-auth/package*.json ./
RUN npm ci --omit=dev

COPY backend-auth/ ./

ENV NODE_ENV=production
ENV PORT=8080

EXPOSE 8080

CMD ["npm", "start"]
