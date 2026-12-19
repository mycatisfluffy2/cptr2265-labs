# syntax=docker/dockerfile:1
# Lab 15 image, updated for standard Maven layout and packaging.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml ./
COPY src/main ./src/main
RUN mvn -B -DskipTests package dependency:copy-dependencies \
    -DincludeScope=runtime -DoutputDirectory=/app/lib \
    && cp target/NotesLogsFinanceWorkspace.jar /app/app.jar

FROM eclipse-temurin:17-jre
ENV PORT=8080 JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
RUN apt-get update \
  && apt-get install -y --no-install-recommends curl \
  && rm -rf /var/lib/apt/lists/* \
  && groupadd -r app && useradd -r -g app -d /app app
WORKDIR /app
COPY --from=build /app/app.jar /app/app.jar
COPY --from=build /app/lib /app/lib
RUN chown -R app:app /app
USER app
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=30s --retries=3 \
  CMD curl -fsS "http://127.0.0.1:${PORT}/health" || exit 1
ENTRYPOINT ["java", "-cp", "/app/app.jar:/app/lib/*", "AppServer"]
