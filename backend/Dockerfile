# Build stage: compile and package the Spring Boot app with the Maven wrapper.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
# Tests run in CI; skipping them here keeps image builds fast.
RUN ./mvnw -B -q package -DskipTests

# Run stage: only the JRE and the jar, running as a non-root user.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 polishflow
COPY --from=build /app/target/*.jar app.jar
USER polishflow
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
