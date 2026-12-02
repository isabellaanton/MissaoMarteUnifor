FROM eclipse-temurin:17-jdk AS compilacao
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src ./src
RUN chmod +x gradlew && ./gradlew --no-daemon bootJar

FROM eclipse-temurin:17-jre
WORKDIR /app
ENV SERVER_ADDRESS=0.0.0.0 PORT=8080 MISSAOMARTE_DADOS=/dados
VOLUME ["/dados"]
EXPOSE 8080
COPY --from=compilacao /app/build/libs/*.jar /app/missao-marte-servidor.jar
ENTRYPOINT ["java", "-jar", "/app/missao-marte-servidor.jar"]
