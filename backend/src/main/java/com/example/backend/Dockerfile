#FROM maven:3.9.6-eclipse-temurin-22-alpine AS build
#COPY src /app/src
#COPY pom.xml /app
#RUN --mount=type=cache,id=m2-cache,sharing=shared,target=/root/.m2  \
#  mvn --file /app/pom.xml package -DskipTests
#RUN mkdir -p /app/target/dependency && (cd /app/target/dependency; jar -xf ../*.jar)
#
#FROM eclipse-temurin:22-jre-alpine
#ARG DEPENDENCY=/app/target/dependency
#COPY --from=build ${DEPENDENCY}/BOOT-INF/lib /app/lib
#COPY --from=build ${DEPENDENCY}/META-INF /app/META-INF
#COPY --from=build ${DEPENDENCY}/BOOT-INF/classes /app
#ENTRYPOINT ["java","-cp","app:app/lib/*","com.example.backend.BackendApplication"]

FROM maven:3.9.6-eclipse-temurin-22-alpine AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN --mount=type=cache,target=/root/.m2 \
    mvn package -DskipTests

RUN mkdir -p target/dependency \
 && (cd target/dependency; jar -xf ../*.jar)

FROM eclipse-temurin:22-jre-alpine
WORKDIR /app

EXPOSE 8000

COPY --from=build /app/target/dependency/BOOT-INF/lib ./lib
COPY --from=build /app/target/dependency/META-INF ./META-INF
COPY --from=build /app/target/dependency/BOOT-INF/classes .

ENTRYPOINT ["java","-cp",".:lib/*","com.example.backend.BackendApplication"]

###
#docker build -t backend .
