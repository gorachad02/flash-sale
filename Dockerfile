
# Perform the extraction in a separate builder container
FROM eclipse-temurin:25-jre-alpine AS builder
WORKDIR /builder

# This points to the built jar file in the target folder
# Adjust this to 'build/libs/*.jar' if you're using Gradle
ARG JAR_FILE=target/*.jar

# Copy the jar file to the working directory and rename it to flash-sale.jar
COPY ${JAR_FILE} flash-sale.jar

# Extract the jar file using an efficient layout
RUN java -Djarmode=tools -jar flash-sale.jar extract --layers --destination extracted

# This is the runtime container
FROM eclipse-temurin:25-jre-alpine
WORKDIR /application

# Create non-root user and group (Alpine syntax)
RUN addgroup -S spring && adduser -S spring -G spring

# Copy the extracted jar contents from the builder container into the working directory in the runtime container
# Every copy step creates a new docker layer
# This allows docker to only pull the changes it really needs
COPY --from=builder /builder/extracted/dependencies/ ./
COPY --from=builder /builder/extracted/spring-boot-loader/ ./
COPY --from=builder /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder /builder/extracted/application/ ./

# Run as non-root
USER spring:spring

# Start the application jar
ENTRYPOINT ["java", "-jar", "flash-sale.jar"]
