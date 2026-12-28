# The JAR is already built and tested by Maven. This file only packages it.
FROM eclipse-temurin:17-jre
RUN useradd --system --no-create-home app
WORKDIR /app
COPY target/payment-service.jar app.jar

# The pipeline passes the build ID. /actuator/info shows it.
ARG APP_VERSION=local
ENV APP_VERSION=$APP_VERSION

USER app
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=50", "-jar", "app.jar"]
