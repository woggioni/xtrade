FROM docker.io/eclipse-temurin:25-jdk-alpine AS build-base
RUN adduser -D luser -u 1000 -g 1000
USER luser
WORKDIR /home/luser

FROM docker.io/eclipse-temurin:25-jre-alpine AS run-base-xtrade
RUN --mount=type=cache,target=/var/cache/apk apk add curl
RUN adduser -S -h /var/lib/xtrade xtrade
USER xtrade
WORKDIR /var/lib/xtrade

FROM docker.io/eclipse-temurin:25-jre-alpine AS run-base-xtrade-micronaut
RUN --mount=type=cache,target=/var/cache/apk apk add curl
RUN adduser -S -h /var/lib/xtrade-micronaut xtrade-micronaut
USER xtrade-micronaut
WORKDIR /var/lib/xtrade-micronaut

FROM docker.io/eclipse-temurin:25-jre-alpine AS run-base-xtrade-spring-boot
RUN --mount=type=cache,target=/var/cache/apk apk add curl
RUN adduser -S -h /var/lib/xtrade-spring-boot xtrade-spring-boot
USER xtrade-spring-boot
WORKDIR /var/lib/xtrade-spring-boot

FROM build-base AS build
ADD --chown=1000:1000 . ./xtrade
WORKDIR /home/luser/xtrade
RUN --mount=type=cache,target=/home/luser/.gradle,uid=1000,gid=1000 ./gradlew distTar

FROM run-base-xtrade-micronaut AS release-xtrade-micronaut
RUN --mount=type=cache,ro,from=build,source=/home/luser/xtrade/xtrade-micronaut/build,target=/build tar -C /var/lib -xf /build/distributions/xtrade-micronaut.tar
ADD xtrade-micronaut/conf/application.yml .
ADD --chown=xtrade-micronaut:xtrade-micronaut https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/2.22.0/opentelemetry-javaagent-2.22.0.jar opentelemetry-javaagent.jar
ENV JAVA_OPTS=-javaagent:opentelemetry-javaagent.jar
ENV MICRONAUT_CONFIG_FILES=file:application.yml
ENTRYPOINT "./bin/xtrade-micronaut"
HEALTHCHECK CMD curl 'http://localhost:8080/actuator/health' -X GET -H 'Accept: application/json'
EXPOSE 8080

FROM run-base-xtrade-spring-boot AS release-xtrade-spring-boot
RUN --mount=type=cache,ro,from=build,source=/home/luser/xtrade/xtrade-spring-boot/build,target=/build tar -C /var/lib -xf /build/distributions/xtrade-spring-boot.tar
ADD xtrade-spring-boot/conf/application.properties .
ADD --chown=xtrade-spring-boot:xtrade-spring-boot https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/2.22.0/opentelemetry-javaagent-2.22.0.jar opentelemetry-javaagent.jar
ENV JAVA_OPTS=-javaagent:opentelemetry-javaagent.jar
ENV SPRING_CONFIG_LOCATION=application.properties
ENTRYPOINT "./bin/xtrade-spring-boot"
HEALTHCHECK CMD curl 'http://localhost:8080/actuator/health' -X GET -H 'Accept: application/json'
EXPOSE 8080

FROM docker.io/eclipse-temurin:25-jre-alpine AS run-base-xcache
RUN --mount=type=cache,target=/var/cache/apk apk add curl
RUN adduser -S -h /var/lib/xcache xcache
USER xcache
WORKDIR /var/lib/xcache

FROM run-base-xcache AS release-xcache
RUN --mount=type=cache,ro,from=build,source=/home/luser/xtrade/xcache/build,target=/build tar -C /var/lib -xf /build/distributions/xcache.tar
ADD xcache/conf/application.properties .
ADD --chown=xcache:xcache https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/2.22.0/opentelemetry-javaagent-2.22.0.jar opentelemetry-javaagent.jar
ENV JAVA_OPTS=-javaagent:opentelemetry-javaagent.jar
ENV SPRING_CONFIG_LOCATION=application.properties
ENTRYPOINT "./bin/xcache"
HEALTHCHECK CMD curl 'http://localhost:8080/actuator/health' -X GET -H 'Accept: application/json'
EXPOSE 8080