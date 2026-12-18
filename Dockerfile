# Giai đoạn 1: build ra file .jar
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x mvnw && ./mvnw -q -DskipTests package

# Giai đoạn 2: chỉ giữ phần cần để chạy
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/blog-0.0.1-SNAPSHOT.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC"
ENTRYPOINT ["java", "-jar", "app.jar"]