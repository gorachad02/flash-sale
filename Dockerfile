FROM eclipse-temurin:25-jre-alpine
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} flash-sale.jar

ENTRYPOINT ["java", "-jar", "flash-sale.jar"]