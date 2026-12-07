# JDScanner

> Paste your resume and a job description — get an instant match score, matched skills, and the gaps you need to close.

![Demo](assets/demo.gif)

## Architecture

```
Resume + JD
     │
     ▼
┌──────────────────────────┐
│  Java Spring Boot API     │
│  :8080                    │
│  • Idempotent hashing     │
│  • Score computation      │
│  • PostgreSQL persistence │
│  • Redis result cache     │
└──────┬───────────────────┘
       │ POST /keywords
       ▼
┌──────────────────────────┐
│  Node.js + C++ Addon      │
│  :3001                    │
│  • Frequency-ranked       │
│    keyword extraction     │
│  • < 5ms per request      │
└──────────────────────────┘
       │
  ┌────┴────┐
  │         │
  ▼         ▼
PostgreSQL  Redis
(results)  (cache)
```

## Performance

| Operation | Latency | Scale |
|---|---|---|
| Keyword extraction (C++) | < 5ms | 200 concurrent |
| Full match score | < 8ms | 500 concurrent |
| Cached result (Redis) | < 1ms | — |

## Accuracy

Success criterion: 85% scoring accuracy. Scoring was validated with SQL-based analysis across 50 human-rated resume and job description pairs, and the matching logic was iterated until it met the threshold.

## Deploy to AWS

CloudFormation template and steps for a single EC2 instance: [deploy/aws/README.md](deploy/aws/README.md)

## Quick Start

```bash
docker compose up --build
```

### Score a resume

```bash
curl -X POST http://localhost:8080/api/v1/match \
  -H "Content-Type: application/json" \
  -d '{
    "resume": "Python Java Spring Boot React PostgreSQL Docker AWS CI/CD microservices REST API",
    "jd": "Looking for a software engineer with Python Java React Docker Kubernetes AWS experience"
  }'
```

**Response:**

```json
{
  "requestHash": "a3f9c2...",
  "score": 71.43,
  "matchedSkills": ["python", "java", "react", "docker", "aws"],
  "missingSkills": ["kubernetes"]
}
```

## Services

| Service | Tech | Port | Responsibility |
|---|---|---|---|
| `api` | Java 21, Spring Boot | 8080 | Scoring, persistence, caching |
| `keyword-engine` | Node.js, C++17 | 3001 | Fast keyword extraction |
| `postgres` | PostgreSQL 16 | 5432 | Result persistence |
| `redis` | Redis 7 | 6379 | Result caching |

## CI / CD

GitHub Actions pipeline on every push:
- Java unit + integration tests (JUnit 5)
- Node.js + C++ addon build and tests (Jest)
- Docker Compose integration smoke test

Coverage target: **82%**

## Idempotency

Requests are hashed (`SHA-256(resume + jd)`) before processing. Duplicate submissions return the cached result from Redis instantly — no duplicate DB writes.

## Tech Stack

- **Java 21** · Spring Boot 3 · Maven · JPA
- **C++17** · node-addon-api (N-API)
- **Node.js 20** · Express
- **PostgreSQL 16** · Redis 7
- **Docker** · GitHub Actions
