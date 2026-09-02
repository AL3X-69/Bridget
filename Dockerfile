## FRONTEND BUILD
FROM node:24 AS frontend
WORKDIR /frontend

COPY src/main/web/package.json src/main/web/yarn.lock ./
RUN corepack enable && yarn install --immutable

COPY --exclude=.pnp.cjs --exclude=.pnp.loader.mjs src/main/web/ .
RUN yarn build

## BACKEND BUILD
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

COPY . .
COPY --from=frontend frontend/dist ./src/main/resources/static

RUN chmod +x ./gradlew
RUN ./gradlew clean bootJar -Pprofile=release --no-daemon

## SERVE
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
