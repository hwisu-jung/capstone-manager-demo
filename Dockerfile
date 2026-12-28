# syntax=docker/dockerfile:1
# 캡스톤 매니저 데모 이미지 (Java 21 / Spring Boot 3.4.10, H2 인메모리 DB 단일 컨테이너)
# Render·Railway·Koyeb 등 PORT 환경변수를 주입하는 PaaS에서 그대로 동작합니다.

# ---------- 1) 빌드 ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts ./
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null 2>&1 || true

COPY src ./src
RUN ./gradlew --no-daemon bootJar -x test \
    && cp "$(ls build/libs/*.jar | grep -v plain | head -n 1)" /workspace/app.jar

# ---------- 2) 실행 ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

COPY --from=build /workspace/app.jar /app/app.jar

ENV SPRING_PROFILES_ACTIVE=demo \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

# application-demo.yml 이 server.port=${PORT:8080} 로 바인딩한다. (PaaS가 PORT를 주면 그 값을 사용)
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
