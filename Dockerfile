FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY target/order-service-1.0.0.jar app.jar

EXPOSE 8080 9090

ENV JAVA_OPTS="-Xmx512m -Xms256m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
