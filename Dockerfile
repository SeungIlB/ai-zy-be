FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# 정확한 .jar 파일을 지정
COPY build/libs/ai_zy-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]