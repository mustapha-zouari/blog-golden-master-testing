FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY facade-interceptor ./facade-interceptor
COPY monolith ./monolith
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre

ARG WILDFLY_VERSION=31.0.1.Final
ENV WILDFLY_HOME=/opt/wildfly

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl ca-certificates \
    && curl -fsSL "https://github.com/wildfly/wildfly/releases/download/${WILDFLY_VERSION}/wildfly-${WILDFLY_VERSION}.tar.gz" -o /tmp/wildfly.tar.gz \
    && tar -xzf /tmp/wildfly.tar.gz -C /opt \
    && mv "/opt/wildfly-${WILDFLY_VERSION}" "$WILDFLY_HOME" \
    && rm /tmp/wildfly.tar.gz \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /workspace/monolith/target/golden-master-demo.war ${WILDFLY_HOME}/standalone/deployments/golden-master-demo.war
EXPOSE 8080
CMD ["/opt/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]
