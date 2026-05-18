# =========================================================================
# STAGE 1: Dependency Caching and Application Compilation
# =========================================================================
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

# Cache Maven dependency layers
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Compile and package application
COPY src ./src
RUN mvn clean package -DskipTests

# =========================================================================
# STAGE 2: Optimized Enterprise Container Runtime Environment
# =========================================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create a non-privileged system user/group for secure execution
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the packaged jar from the compilation layer
COPY --from=builder /app/target/*.jar app.jar

# Expose Auth Service port
EXPOSE 8081

# Set production JVM flags (G1GC, container-aware RAM settings, urandom entropy source)
ENTRYPOINT ["java", \
            "-XX:MaxRAMPercentage=75.0", \
            "-XX:+UseG1GC", \
            "-Djava.security.egd=file:/dev/./urandom", \
            "-jar", \
            "app.jar"]
