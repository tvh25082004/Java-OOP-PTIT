# Stage 1: Build the application
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app
# Copy the pom.xml and download dependencies
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN chmod +x ./mvnw
RUN ./mvnw dependency:go-offline -B

# Copy the source code and build
COPY src src
RUN ./mvnw clean package -DskipTests

# Stage 2: Create a minimal base image to run the application
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built jar file from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Run the jar
ENTRYPOINT ["java", "-jar", "app.jar"]

#