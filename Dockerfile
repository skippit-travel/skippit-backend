FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /app
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline
COPY ./src ./src
RUN ./mvnw clean install -DskipTests

FROM eclipse-temurin:21-jre-jammy
RUN useradd --system --uid 10001 skippit
WORKDIR /app
EXPOSE 8080
COPY --from=builder /app/target/*.jar /app/*.jar
USER skippit

#ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=stag", "/app/*.jar" ]
ENTRYPOINT ["java", "-jar", "/app/*.jar" ]