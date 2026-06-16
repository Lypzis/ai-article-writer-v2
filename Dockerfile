# syntax=docker/dockerfile:1.7

FROM gradle:8-jdk21 AS build

ARG APP_NAME=ai-article-writer-v2
WORKDIR /home/gradle/project

COPY --chown=gradle:gradle . .

RUN gradle --no-daemon installDist

FROM eclipse-temurin:21-jre-alpine

ARG APP_NAME=ai-article-writer-v2
ENV APP_NAME=${APP_NAME}
ENV PORT=8080

WORKDIR /app

COPY --from=build /home/gradle/project/build/install/${APP_NAME}/ ./

EXPOSE 8080

CMD ["sh", "-c", "exec ./bin/${APP_NAME}"]

