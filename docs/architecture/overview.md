# Banking Platform Architecture

```mermaid
flowchart LR
    Client[Client / Postman] --> Gateway[API Gateway :8072]
    Gateway --> Accounts[Accounts Service :8080]
    Gateway --> Cards[Cards Service :9000]
    Gateway --> Loans[Loans Service :8090]
    Accounts --> Eureka[Eureka Discovery :8070]
    Cards --> Eureka
    Loans --> Eureka
    Accounts --> Kafka[(Kafka)]
    Kafka --> Message[Message Service]
    Gateway --> Redis[(Redis)]
    Accounts --> Config[Config Server :8071]
    Cards --> Config
    Loans --> Config
    Gateway --> Config
    Accounts --> DB1[(Accounts H2 / external DB)]
    Cards --> DB2[(Cards H2 / external DB)]
    Loans --> DB3[(Loans H2 / external DB)]
    Gateway --> Keycloak[Keycloak :7080]
    Services --> Telemetry[OpenTelemetry / LGTM]
```

The diagram describes the included service topology. Each business service owns its own persistence configuration. The sample defaults use H2 for local development; production deployments should supply managed database instances and secrets through the deployment environment.
