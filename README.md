# Java architecture demo

Ten independent Java HTTP services. Each `/` endpoint calls the health endpoints of its declared dependencies; `/health` returns its own status. No database or OpenTelemetry is included.

## Dependencies

gateway -> customer-service, order-service
order-service -> catalog-service, inventory-service, payment-service, shipping-service, notification-service
catalog-service -> pricing-service
inventory-service -> catalog-service
shipping-service -> inventory-service
notification-service -> customer-service
pricing-service -> promotion-service

The service.json files describe the same dependencies for ChangeRadar discovery. These are declared relationships, not verified runtime traces.

## Run

Install JDK 17 or later. In a separate PowerShell terminal for each service, from this repository directory, run:

```powershell
java --add-modules jdk.httpserver services/gateway/Main.java
java --add-modules jdk.httpserver services/customer-service/Main.java
java --add-modules jdk.httpserver services/order-service/Main.java
java --add-modules jdk.httpserver services/catalog-service/Main.java
java --add-modules jdk.httpserver services/inventory-service/Main.java
java --add-modules jdk.httpserver services/payment-service/Main.java
java --add-modules jdk.httpserver services/shipping-service/Main.java
java --add-modules jdk.httpserver services/notification-service/Main.java
java --add-modules jdk.httpserver services/pricing-service/Main.java
java --add-modules jdk.httpserver services/promotion-service/Main.java
```

Open http://127.0.0.1:8200/ after starting all services. Stop each process with Ctrl+C. A service returns 502 if a dependency is unavailable.

## Discover

Set LOCAL_GIT_ROOTS to the parent directory containing this repository and configure a local_git integration. Select an application in ChangeRadar, open Architecture, select the integration, enter java-architecture-demo as the repository, and run discovery. The graph should contain ten services and the relationships in their service.json files.
