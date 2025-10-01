FROM maven:3.8.6-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-slim
WORKDIR /app
COPY --from=build /app/target/voice-rag-assistant-1.0.0.jar app.jar
EXPOSE 8762
ENV OPENAI_API_KEY=""
ENV SERVER_PORT=8762
ENTRYPOINT ["java", "-jar", "app.jar"]

