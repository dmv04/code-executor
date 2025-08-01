FROM eclipse-temurin:21-jdk AS build

ENV http_proxy=
ENV https_proxy=
ENV HTTP_PROXY=
ENV HTTPS_PROXY=

WORKDIR /build

COPY . .

RUN ./gradlew --no-daemon test build

RUN mkdir -p /tmp && chmod 777 /tmp

FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY --from=build /build/build/libs/code_compiler-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar","--host", "localhost", "--port", "8080"]