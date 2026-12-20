# ContractIQ

![CI](https://github.com/Rohitrky2021/ContractIQ/actions/workflows/ci.yml/badge.svg)
![Java 21](https://img.shields.io/badge/Java-21-blue)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)

AI service that extracts structured payment terms from contracts using **Gemini** via **Spring AI**, stores them in **PostgreSQL**, and validates invoices/payments against them with structured `PASS`/`FAIL` checks.

**Live preview (offline in-browser demo):** https://rohitrky2021.github.io/ContractIQ/

## Features

- **Structured AI Extraction:** Uses Spring AI `ChatClient` (`.entity(ExtractedTerms.class)`) pointed at Gemini's OpenAI-compatible endpoint (`gemini-2.5-flash`).
- **Offline Fallback:** Includes `RegexTermExtractor` (INR/USD amounts, `Net 30`, late fee `%`, due dates), automatically used under the `offline` profile or if the AI call fails.
- **Payment Validation:** Pure Java `PaymentValidator` checking currency match, on-time status, amount equality (within `0.01`), and late fee calculation.
- **REST API & Persistence:** Spring Boot 3.3 + Spring Data JPA (H2 for `dev`/`offline`, PostgreSQL for `prod`), Jakarta Validation, global 404/400 handler, and CORS for `http://localhost:4200`.

## Architecture

```mermaid
flowchart LR
    UI["Angular UI (localhost:4200)"] --> API["Spring Boot API (ContractIQ)"]
    API --> AI["Spring AI 1.0 (ChatClient)"]
    AI --> Gemini["Gemini 2.5 Flash"]
    API --> DB["PostgreSQL / H2"]
```

## Quick Start

### Run locally (H2 + offline regex extractor)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=offline
```

### Run locally with Gemini + H2 (`dev` profile)

```bash
export GEMINI_API_KEY="your-gemini-api-key"
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Run with Docker Compose (PostgreSQL 16 + App)

```bash
export GEMINI_API_KEY="your-gemini-api-key"
docker compose up --build
```

## API Examples

### 1. Create a contract & extract terms

```bash
curl -X POST http://localhost:8080/api/contracts \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Cloud Migration Services Agreement",
    "text": "Agreement between Acme Retail Pvt Ltd and Veridian Cloud Labs. Total fee: INR 5,00,000. Terms: Net 30. Due date: 2026-05-15. Late fee of 2% applies."
  }'
```

### 2. Fetch a contract

```bash
curl http://localhost:8080/api/contracts/1
```

### 3. Validate a payment

```bash
curl -X POST http://localhost:8080/api/contracts/1/validate \
  -H "Content-Type: application/json" \
  -d @samples/payment-late.json
```

## Project Structure

```text
contractiq/
├── .github/workflows/ci.yml
├── .mvn/wrapper/maven-wrapper.properties
├── docs/index.html
├── samples/
│   ├── sample-contract.txt
│   └── payment-late.json
├── src/
│   ├── main/java/com/rohit/contractiq/
│   │   ├── ContractIqApplication.java
│   │   ├── ai/ (ExtractedTerms, RegexTermExtractor, TermExtractor)
│   │   ├── model/ (Contract, ContractTerms, Payment)
│   │   ├── repository/ (ContractRepository)
│   │   ├── service/ (ContractNotFoundException, ContractService, PaymentValidator, ValidationReport)
│   │   └── web/ (ContractController, CorsConfig, GlobalExceptionHandler)
│   ├── main/resources/application.yml
│   └── test/java/com/rohit/contractiq/
│       ├── ai/RegexTermExtractorTest.java
│       ├── service/PaymentValidatorTest.java
│       └── web/ContractControllerTest.java
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Roadmap

- Angular frontend in `/frontend`
- Vertex AI integration option
- PDF contract upload via Apache Tika
- Authentication & role-based access control

## License

MIT License — © 2026 Rohit Yadav
