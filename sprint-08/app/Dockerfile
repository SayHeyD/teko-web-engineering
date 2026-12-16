FROM maven:3-eclipse-temurin-25 AS build

WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package

FROM eclipse-temurin:25-jdk AS jdk

FROM ghcr.io/eclipse-ee4j/glassfish:8.0.5

# The official image ships JDK 21; replace it with JDK 25 at the same JAVA_HOME
USER root
RUN rm -rf /opt/java/openjdk
COPY --from=jdk /opt/java/openjdk /opt/java/openjdk
ENV JAVA_VERSION=jdk-25
USER glassfish

# /deploy is GlassFish's autodeploy directory in this image
COPY --from=build /build/target/vibe-1.0.0.war /deploy/
