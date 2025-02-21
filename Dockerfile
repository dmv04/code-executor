FROM eclipse-temurin:21-jdk AS build

WORKDIR /build

COPY . .

RUN ./gradlew --no-daemon build

EXPOSE 8080

FROM eclipse-temurin:21-jdk

# Создание рабочей директории
WORKDIR /app

COPY --from=build /build/build/libs/code_compiler-0.0.1-SNAPSHOT.jar /app/app.jar

# Задание команды для запуска
CMD ["java", "-jar", "app.jar"]