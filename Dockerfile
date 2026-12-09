FROM fintlabsacr.azurecr.io/vigo-azure-ad-frontend:latest AS client

FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app
COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/
COPY libs/ libs/
COPY src/ src/
COPY --from=client /src/build/ src/main/resources/static/
RUN sed -i 's/\r$//' gradlew && ./gradlew --no-daemon build

FROM gcr.io/distroless/java17-debian13
ENV JAVA_TOOL_OPTIONS="-XX:+ExitOnOutOfMemoryError"
COPY --from=builder /app/build/libs/vigo-azure-ad-service-*.jar /data/vigo-azure-ad-service.jar
CMD ["/data/vigo-azure-ad-service.jar"]
