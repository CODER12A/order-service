# --- Stage 1: The Build Stage ---
# Use a specific Maven image as the builder environment
FROM maven:3.9.6-eclipse-temurin-17-focal AS builder

# Set the working directory
WORKDIR /workspace

# Copy the pom.xml first to leverage Docker's layer caching.
# If the dependencies in pom.xml don't change, Docker will reuse the cached layers.
COPY pom.xml .

# Download all the dependencies
RUN mvn dependency:go-offline

# Copy the rest of the source code
COPY src ./src

# Package the application, skipping tests as they're not needed for the final artifact
RUN mvn package -DskipTests

# --- Stage 2: The Runtime Stage ---
# Use a minimal JRE image for a smaller and more secure final image
# Switched to eclipse-temurin which is a reliable and available OpenJDK distribution
FROM eclipse-temurin:17-jre

# Set a non-root user for enhanced security
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

# Define an argument for the JAR file path for clarity
ARG JAR_FILE=/workspace/target/*.jar

# Copy the built JAR file from the 'builder' stage
COPY --from=builder ${JAR_FILE} app.jar

# Expose the port the application runs on
EXPOSE 8080

# The command to run the application when the container starts
ENTRYPOINT ["java","-jar","/app.jar"]

