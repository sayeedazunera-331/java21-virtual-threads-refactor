[![Java 21 Maven CI](https://https://github.com/actions/workflows/ci.yml/badge.svg)](https://https://github.com/actions/workflows/ci.yml)

# Legacy Monolith to Java 21 (Virtual Threads) Modernization

A side-by-side backend modernization and performance tuning case study built with **Java 21**, **Spring Boot**, and **Azure SQL / SQL Server**. Demonstrates how combining **Project Loom Virtual Threads** with **JPA `JOIN FETCH` query optimization** eliminates thread-pool exhaustion and N+1 database bottlenecks—achieving a **9.6x throughput increase** under concurrent load.

## Before vs. After Architecture

```mermaid
flowchart LR
    subgraph Legacy ["Legacy Architecture (Platform Threads + N+1)"]
        direction TB
        C1[60 Concurrent Clients] --> T1[Tomcat Pool: 20 Platform Threads]
        T1 -->|Blocks Thread 150ms| EXT1[External Tax Service]
        T1 -->|401 Queries / Request| DB1[(SQL Server)]
    end

    subgraph Modern ["Modern Java 21 (Virtual Threads + JOIN FETCH)"]
        direction TB
        C2[60 Concurrent Clients] --> T2[Java 21 Virtual Threads]
        T2 -->|Unmounts Carrier Thread| EXT2[External Tax Service]
        T2 -->|1 Single JOIN FETCH Query| DB2[(SQL Server)]
    end
```

## Real Concurrency Benchmark (`benchmark.ps1`)
Firing **60 concurrent requests** against a seeded SQL Server database (**2,000 orders / 6,000 line items**) with a simulated **150ms** external service call and a constrained 20-thread server pool:

| Metric | Legacy (`/api/v1/reports/legacy`) | Modern Java 21 (`/api/v1/reports/modern`) | Improvement |
| :--- | :--- | :--- | :--- |
| **Execution Model** | Platform Threads (`http-nio-8081-exec-*`) | Java 21 Virtual Threads (`VirtualThread`) | Non-blocking I/O |
| **SQL Queries / Request** | 401 queries (`1 + 200 + 200` N+1) | **1 query** (`JOIN FETCH`) | **99.7% fewer queries** |
| **Total Time (60 reqs)** | `20.53 s` | **`2.14 s`** | **~9.6x faster (-89.6%)** |
| **Throughput** | `2.92 req/s` | **`28.09 req/s`** | **+862% throughput** |

### Raw Benchmark Output
```text
--- [LEGACY] Benchmark Results ---
Mode          : LEGACY
TotalRequests : 60
TotalTimeSec  : 20.53 s
ThroughputRPS : 2.92 req/s
SampleThread  : Thread[#83,http-nio-8081-exec-2,5,main]

--- [MODERN] Benchmark Results ---
Mode          : MODERN
TotalRequests : 60
TotalTimeSec  : 2.14 s
ThroughputRPS : 28.09 req/s
SampleThread  : VirtualThread[#229,tomcat-handler-123]/runnable@ForkJoinPool-1-worker-11
```

## Key Engineering Refactors
1. **Eliminated Thread-Pool Starvation (`spring.threads.virtual.enabled=true`):** Replaced blocking platform servlet threads with lightweight Java 21 Virtual Threads that unmount during blocking network/database I/O.
2. **Resolved JPA N+1 Query Explosion:** Replaced lazy-loaded collection traversal (`findTop200ByOrderByIdDesc`) with a single `JOIN FETCH` projection (`findRecentOrdersOptimized`), cutting database round-trips from 401 to 1 per API call.
3. **Automated Data Seeding (`DataSeeder`):** Automatically populates 50 enterprise customers, 2,000 orders, and 6,000 line items on first boot so benchmarks run against realistic relational volume.

## Quick Start

1. **Start SQL Server via Docker:**
   ```bash
   docker compose up -d
   ```
2. **Create the database:**
   ```bash
   docker exec -it modernization-sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "YourStrong@Password123" -C -Q "CREATE DATABASE order_modernization;"
   ```
3. **Run the Spring Boot application (auto-seeds 2,000 orders on startup):**
   ```bash
   ./mvnw spring-boot:run
   ```
4. **Run the concurrency benchmark (`PowerShell`):**
   ```powershell
   .\benchmark.ps1 -Mode modern -Requests 60
   ```


