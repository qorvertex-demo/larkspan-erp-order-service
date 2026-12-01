# Build context is the PARENT directory, so the contracts repository is visible:
#   docker build -f erp-order-service/Dockerfile -t larkspan/erp-order-service .
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /src
COPY contracts/xsd contracts/xsd
COPY erp-order-service/pom.xml erp-order-service/pom.xml
RUN mvn -B -f erp-order-service/pom.xml dependency:go-offline -q
COPY erp-order-service/src erp-order-service/src
RUN mvn -B -f erp-order-service/pom.xml package

FROM quay.io/wildfly/wildfly:26.1.3.Final-jdk11
COPY erp-order-service/wildfly/configure.cli /opt/jboss/configure.cli
COPY --from=build /src/erp-order-service/target/erp-order-service.war /opt/jboss/wildfly/standalone/deployments/
EXPOSE 8080
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-c", "standalone-full.xml", "-b", "0.0.0.0"]
