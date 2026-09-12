FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY . .

RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests

EXPOSE 8080

# Render provides PORT at runtime; use 8080 locally when PORT is not set.
CMD ["sh", "-c", "java -jar target/examhub-0.0.1-SNAPSHOT.jar --server.port=${PORT:-8080}"]