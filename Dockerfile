FROM eclipse-temurin:24-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app

COPY build/libs/*.jar app.jar

RUN chown -R app:app /app

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]