# Spring Framework 6: Beginner to Guru

[![Maven Build](https://github.com/dboeckli/spring-6-resttemplate/actions/workflows/maven-build.yml/badge.svg)](https://github.com/dboeckli/spring-6-resttemplate/actions/workflows/maven-build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_spring-6-resttemplate&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=dboeckli_spring-6-resttemplate)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_spring-6-resttemplate&metric=coverage)](https://sonarcloud.io/summary/new_code?id=dboeckli_spring-6-resttemplate)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_spring-6-resttemplate&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=dboeckli_spring-6-resttemplate)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_spring-6-resttemplate&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=dboeckli_spring-6-resttemplate)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_spring-6-resttemplate&metric=security_rating)](https://sonarcloud.io/summary/new_code?id=dboeckli_spring-6-resttemplate)

## spring-6-resttemplate

This project acts as a client to the spring-6-resttemplate which runs on port 8086.
Required other modules up and running:
- this application runs on port 8086/30086
- authentication server on port 9000/30900
- mvc module running on port 8081/30081
- gateway module running on port 8080/30080

## Web Interface

This application includes a web interface that allows users to interact with the beer data through a browser. The web interface provides the following features:

- View a paginated list of beers
- Navigate through pages of beer listings
- View details of individual beers

To access the web interface, start the application and navigate to:
- http://localhost:8086/beers
- http://localhost:30086/beers

To access the openapi ui from the mvc server:
- http://localhost:8081/swagger-ui/index.html
- http://localhost:30081/swagger-ui/index.html

## Overview

All components are started automatically with the help of docker-compose.

Without Gateway

```mermaid
graph LR
    Client(["💻 Client"])

    subgraph Auth ["OAuth2"]
        AuthServer["Spring Auth Server\n:9000"]
    end

    subgraph WebApp ["Web Client"]
        App["Spring RestTemplate\n:8086"]
    end

    subgraph Backends ["Backend Services"]
        RestMvc["Spring REST MVC\n:8081"]
    end

    subgraph Messaging ["Messaging"]
        Kafka[("Kafka\n:9092")]
    end

    subgraph Drinks ["Drink Microservices"]
        Cold["spring-6-cold-micro-service\n(ColdListener)"]
        Cool["spring-6-cool-micro-service\n(CoolListener)"]
        IceCold["spring-6-icecold-micro-service\n(IceColdListener)"]
    end

    subgraph Databases ["Databases"]
        MySQL[("MySQL")]
    end

    AuthServer -->|"issues JWT"| Client
    Client <-->|"HTTP (Bearer JWT)"| App
    App -->|"client credentials"| AuthServer
    App <-->|"RestTemplate /api/v1/**"| RestMvc
    RestMvc -->|"validates JWT"| AuthServer
    RestMvc <--> MySQL
    RestMvc <-->|"order.placed"| Kafka
    RestMvc -->|"drink.request.cold\n(GOSE, WHEAT)"| Kafka
    RestMvc -->|"drink.request.cool\n(STOUT, PORTER, ALE, IPA, PALE_ALE)"| Kafka
    RestMvc -->|"drink.request.icecold\n(LAGER, SAISON)"| Kafka
    Kafka -->|"drink.request.cold"| Cold
    Kafka -->|"drink.request.cool"| Cool
    Kafka -->|"drink.request.icecold"| IceCold
    Cold -->|"drink.prepared"| Kafka
    Cool -->|"drink.prepared"| Kafka
    IceCold -->|"drink.prepared"| Kafka
    Kafka -->|"drink.prepared"| RestMvc
```

With Gateway

```mermaid
graph LR
    Client(["💻 Client"])

    subgraph Auth ["OAuth2"]
        AuthServer["Spring Auth Server\n:9000"]
    end

    subgraph WebApp ["Web Client"]
        App["Spring RestTemplate\n:8086"]
    end

    subgraph Backends ["Backend Services"]
        Gateway["Spring Gateway\n:8080"]
        RestMvc["Spring REST MVC\n:8081"]
    end

    subgraph Messaging ["Messaging"]
        Kafka[("Kafka\n:9092")]
    end

    subgraph Drinks ["Drink Microservices"]
        Cold["spring-6-cold-micro-service\n(ColdListener)"]
        Cool["spring-6-cool-micro-service\n(CoolListener)"]
        IceCold["spring-6-icecold-micro-service\n(IceColdListener)"]
    end

    subgraph Databases ["Databases"]
        MySQL[("MySQL")]
    end

    AuthServer -->|"issues JWT"| Client
    Client <-->|"HTTP (Bearer JWT)"| App
    App -->|"client credentials"| AuthServer
    App <-->|"RestTemplate /api/v1/**"| Gateway
    Gateway -->|"routes"| RestMvc
    RestMvc -->|"validates JWT"| AuthServer
    RestMvc <--> MySQL
    RestMvc <-->|"order.placed"| Kafka
    RestMvc -->|"drink.request.cold\n(GOSE, WHEAT)"| Kafka
    RestMvc -->|"drink.request.cool\n(STOUT, PORTER, ALE, IPA, PALE_ALE)"| Kafka
    RestMvc -->|"drink.request.icecold\n(LAGER, SAISON)"| Kafka
    Kafka -->|"drink.request.cold"| Cold
    Kafka -->|"drink.request.cool"| Cool
    Kafka -->|"drink.request.icecold"| IceCold
    Cold -->|"drink.prepared"| Kafka
    Cool -->|"drink.prepared"| Kafka
    IceCold -->|"drink.prepared"| Kafka
    Kafka -->|"drink.prepared"| RestMvc
```

The Integration Test only covers the scenario without gateway. See project spring-6-restclient for integration test with gateway.

## Sandbox (local dev environment)

The sandbox consists of the app (Spring Boot, port 8086) plus MySQL, Kafka, an auth-server
(port 9000) and the rest-mvc backend, provided by `compose.yaml`. The services start automatically
via spring-boot-docker-compose when the app boots with the `docker` profile.

### Start the sandbox (opencode-sandbox-kit)

The sandbox is provisioned by the opencode-sandbox-kit and runs as a Docker container. It mounts this
repo, starts opencode, and connects the IntelliJ MCP server.

Allow the kit source (Codeberg without cloning):

```powershell
sbx settings set kit.allowedSources --% "[\"docker.io/\",\"github.com/dboeckli/\",\"codeberg.org/dboeckli/\"]"
```

Start a new sandbox:

```powershell
sbx run docker.io/domboeckli/sbx-opencode:latest `
    --skills=off `
    --static-mcp idea,k8s,docker `
    . `
    "C:\development\maven-repo:ro"
```

## Kubernetes

### Generate Config Map for mysql init script

When updating 'src/scripts/init-mysql-mysql.sql', apply the changes to the Kubernetes ConfigMap:

```bash
kubectl create configmap mysql-init-script --from-file=init.sql=src/scripts/init-mysql.sql --dry-run=client -o yaml | Out-File -Encoding utf8 k8s/mysql-init-script-configmap.yaml
```

To run maven filtering for destination target/k8s and target target/helm run:

```bash
mvn clean install -DskipTests 
```

### Deployment with Kubernetes

Deployment goes into the default namespace.

To deploy all resources:

```bash
kubectl apply -f target/k8s/
```

To remove all resources:

```bash
kubectl delete -f target/k8s/
```

Check

```bash
kubectl get deployments -o wide
kubectl get pods -o wide
```

You can use the actuator rest call to verify via port 30086

### Deployment with Helm

Be aware that we are using a different namespace here (not default).

Go to the directory where the tgz file has been created after 'mvn install'

```powershell
cd target/helm/repo
```

unpack

```powershell
$file = Get-ChildItem -Filter spring-6-resttemplate-chart-*.tgz | Select-Object -First 1
tar -xvf $file.Name
```

install

```powershell
$APPLICATION_NAME = Get-ChildItem -Directory | Where-Object { $_.LastWriteTime -ge $file.LastWriteTime } | Select-Object -ExpandProperty Name
helm upgrade --install $APPLICATION_NAME ./$APPLICATION_NAME --namespace spring-6-resttemplate --create-namespace --wait --timeout 5m --debug --render-subchart-notes
```

show logs and show event

```powershell
kubectl get pods -n spring-6-resttemplate
```

replace $POD with pods from the command above

```powershell
kubectl logs $POD -n spring-6-resttemplate --all-containers
```

Show Details and Event

$POD_NAME can be: spring-6-resttemplate-mongodb, spring-6-resttemplate

```powershell
kubectl describe pod $POD_NAME -n spring-6-resttemplate
```

Show Endpoints

```powershell
kubectl get endpoints -n spring-6-resttemplate
```

test

```powershell
helm test $APPLICATION_NAME --namespace spring-6-resttemplate --logs
```

status

```powershell
helm status $APPLICATION_NAME --namespace spring-6-resttemplate
```

uninstall

```powershell
helm uninstall $APPLICATION_NAME --namespace spring-6-resttemplate
```

delete all

```powershell
kubectl delete all --all -n spring-6-resttemplate
```

create busybox sidecar

```powershell
kubectl run busybox-test --rm -it --image=busybox:1.36 --namespace=spring-6-resttemplate --command -- sh
```

You can use the actuator rest call to verify via port 30086

## Credits

Many thanks to **John Thompson** ([@springframeworkguru](https://github.com/springframeworkguru), [springframework.guru](https://springframework.guru))
for his excellent Spring Framework / Spring Boot courses on Udemy.
