# [배포 준비 - 권기쁨] Render Web Service 용 이미지 (배포 매뉴얼 2-1)
# 1단계에서 jar 를 빌드하고, 2단계 이미지에는 실행에 필요한 JRE 와 jar 만 담는다.

# 1단계: 빌드
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
# 의존성만 먼저 받아 두면, 코드만 바뀐 배포에서는 이 층을 다시 쓰므로 빌드가 빨라진다
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null
COPY src src
RUN ./gradlew bootJar -x test --no-daemon

# 2단계: 실행
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
