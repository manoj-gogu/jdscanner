# JDScanner

> Paste your resume and a job description — get an instant match score, matched skills, and the gaps you need to close.

## Architecture

```
Resume + JD
     │
     ▼
┌──────────────────────────┐        ┌────────────┐
│  Java Spring Boot API     │◄──────►│  Redis      │  result cache, 24h TTL
│  :8080                    │        └────────────┘
│  • Request hashing        │        ┌────────────┐
│  • Score computation      │───────►│ PostgreSQL  │  one row per unique request
└──────┬───────────────────┘        └────────────┘
       │ POST /keywords
       ▼
┌──────────────────────────┐
│  Node.js + C++ Addon      │
│  :3001                    │
│  • Frequency-ranked       │
│    keyword extraction     │
└──────────────────────────┘
```

The score is the share of the job description's top 30 keywords that also appear among the resume's top 30.

Requests are hashed with SHA-256. A repeat request is served from Redis without rescoring. If Redis or PostgreSQL is unavailable, the API logs a warning and still returns a score.

## Performance

Local load test with k6, full stack in Docker on an Apple M5 laptop, 30 seconds per run:

| Request type | Concurrent users | Requests/sec | p95 latency | Failures |
|---|---|---|---|---|
| New | 50 | 4,000 to 7,000 | 23ms | 0% |
| New | 500 | 3,500 to 6,700 | 190 to 220ms | 0% |
| Cached | 50 | ~45,000 | 2ms | 0% |
| Cached | 500 | ~49,000 | 19ms | 0% |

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
| `api` | Java 21, Spring Boot | 8080 | Scoring, caching, persistence |
| `keyword-engine` | Node.js, C++17 | 3001 | Keyword extraction |
| `postgres` | PostgreSQL 16 | 5432 | Result storage |
| `redis` | Redis 7 | 6379 | Result cache |

## CI / CD

GitHub Actions pipeline on every push:
- Java build and unit tests (Maven, JUnit 5)
- C++ addon build and Jest tests
- Docker Compose smoke test, including storage and cache checks

## Tech Stack

- **Java 21** · Spring Boot 3 · Maven · JPA
- **C++17** · node-addon-api (N-API)
- **Node.js 20** · Express
- **PostgreSQL 16** · Redis 7
- **Docker** · GitHub Actions
