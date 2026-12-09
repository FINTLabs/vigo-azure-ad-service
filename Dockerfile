FROM fintlabsacr.azurecr.io/vigo-azure-ad-frontend:latest AS client

FROM eclipse-temurin:21-jdk@sha256:e96f80a2a47215f3bab2927bbdae032cbd0bee7a402a5efd0a6b55e8dc55771a AS builder
WORKDIR /app
COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/
COPY libs/ libs/
COPY src/ src/
COPY --from=client /src/build/ src/main/resources/static/
RUN sed -i 's/\r$//' gradlew && ./gradlew --no-daemon build

FROM gcr.io/distroless/java21-debian13@sha256:e5ddc8b22604bf842e43e0e3cc6694da4c3440714749121f024e2ee1d1808539
ENV JAVA_TOOL_OPTIONS="-XX:+ExitOnOutOfMemoryError"
COPY --from=builder /app/build/libs/vigo-azure-ad-service-*.jar /data/vigo-azure-ad-service.jar
CMD ["/data/vigo-azure-ad-service.jar"]
