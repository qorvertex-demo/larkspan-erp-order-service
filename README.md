> **Part of the [QorVertex live demo](https://qorvertex.com).** A small sample application that shows one part of Larkspan Outfitters, a fictional retailer whose repositories span two generations of technology, coupled through shared databases, message queues and API contracts. It is intentionally minimal and not production code.

# erp-order-service

> **Larkspan Outfitters is a fictional company.** This repository is sample code
> written for the QorVertex demo; the business, its people and its data are invented.

The legacy order system, running on **WildFly** since 2014 (Java EE 8, built for
Java 8). Partners submit orders to it over **SOAP**; the back-office
(`store-admin`) uses the same interface for phone orders. It writes orders into
the ERP database and announces each one on **JMS**.

| | |
|---|---|
| exposes | SOAP `OrderService`: `SubmitOrder`, `GetOrderStatus` (document/literal, `urn:larkspan:orders:v1`) |
| contract | `order-v1.xsd` from the `contracts` repository; WSDL in `src/main/webapp/WEB-INF/wsdl/` |
| database | SQL Server, `erp` schema owned by `erp-db`: reads `erp.Customer`, `erp.Item`, `erp.Invoice`; writes `erp.OrderHeader`, `erp.OrderLine` (JPA/Hibernate) |
| publishes | JMS topic `OrderSubmitted` (XML body, see `OrderSubmittedMessage`) |
| consumes | JMS queue `InvoicePosted` (message-driven bean) |
| runs on | WildFly 26, `standalone-full`; datasource and destinations in `wildfly/configure.cli` |

Subscribers to `OrderSubmitted`: `erp-billing` (invoices it) and
`order-events-bridge` (copies it onto Kafka as `order.placed`).

## Layout

```
src/main/java/.../domain/      JPA entities over the erp schema
src/main/java/.../ws/          the SOAP endpoint
src/main/java/.../ws/types/    JAXB classes generated from order-v1.xsd (committed; scripts/xjc.sh)
src/main/java/.../service/     order intake and its rules
src/main/java/.../messaging/   JMS publisher, InvoicePosted MDB, status cache
src/main/webapp/WEB-INF/       WSDL, jboss-web.xml, beans.xml
wildfly/configure.cli          ErpDS datasource, OrderSubmitted topic, InvoicePosted queue
```

## Build and test

The build reads `order-v1.xsd` from `../larkspan-contracts`, so check both out side by side.

```sh
mvn package          # Java 8; runs the unit tests and builds target/erp-order-service.war
```

The unit tests cover the submission rules and the message format. Nothing here
was run against WildFly or SQL Server for the demo: the service is complete
enough to deploy (`Dockerfile`, `wildfly/configure.cli`, which also needs the
Microsoft JDBC driver installed as the `com.microsoft.sqlserver` module), but
it has not been stood up.

## License

MIT
