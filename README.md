# CryptoPulse

Crypto prices + trends + news, with an AI assistant that can explain trends,
summarize articles, and translate them on request. Built by merging two
earlier projects (CryptoExchange, NewsApp) into one product with a real
AI-agent layer on top.

## Why this project
Most portfolio projects wrap a single API. This one demonstrates **tool-using
AI**: the assistant decides *when* to pull live price/trend/news data via
function calling, rather than the developer hardcoding intent detection —
that's the piece worth explaining in an interview.

## Architecture

```
React frontend (dashboard + chat)
        |
        v
Spring Boot API  --->  CoinGecko API   (prices, trends)
   |        --->  NewsAPI         (articles)
   |        --->  Anthropic API   (chat, with tool-calling back into
   |                                the two services above)
   v
PostgreSQL (cache layer, keeps you under free-tier rate limits)
```

## Current status: Phase 1 (this scaffold)
- [x] `/api/crypto/{coinId}/price` and `/trend` — CoinGecko-backed, cached
- [x] `/api/news` — NewsAPI-backed, cached
- [x] `/api/chat` — Anthropic-powered assistant with 3 real tools (price,
      trend, news) wired via function calling; summarize/translate are
      handled by the model itself once it has the raw text
- [x] Dockerfile + docker-compose (Postgres + backend)
- [x] GitHub Actions CI

## Roadmap

### Phase 1 — Core APIs + chat (done in this scaffold)
Get it running locally, get an Anthropic API key and a NewsAPI key, try the
`/api/chat` endpoint with a few different questions.

### Phase 2 — Frontend
- React dashboard: price ticker + trend chart (recharts) for a few top coins
- News feed panel
- Chat panel (a simple message list + input, calling `/api/chat`)
- Wire loading/error states for when free-tier rate limits get hit

### Phase 3 — Make the data layer real
- Persist prices/news to Postgres on a schedule (Spring `@Scheduled`) instead
  of only caching per-request, so the dashboard has data even if an external
  API is briefly down
- Add a `/api/crypto/watchlist` so a user can pick coins to track

### Phase 4 — Polish the AI layer
- Add conversation memory (store messages per `conversationId` in Postgres)
  so follow-up questions like "and what about yesterday?" work
- Add a `get_market_overview` tool that summarizes multiple coins at once
- Add basic guardrails: what happens if a user asks something totally
  unrelated to crypto/news — test and tune the system prompt

### Phase 5 — Ship it
- Push Docker images from CI
- Deploy backend (Render/Railway) + frontend (Vercel)
- Record a short demo GIF for your README and resume link

## Local development

```bash
# from the repo root — needs NEWS_API_KEY and ANTHROPIC_API_KEY exported first
export NEWS_API_KEY=your_newsapi_key
export ANTHROPIC_API_KEY=your_anthropic_key
docker compose up --build
```

API will be at `http://localhost:8080`.

### API (Phase 1)

| Method | Endpoint                        | Notes |
|--------|----------------------------------|-------|
| GET    | `/api/crypto/{coinId}/price`     | e.g. `bitcoin`, `ethereum` (CoinGecko ids) |
| GET    | `/api/crypto/{coinId}/trend?days=7` | historical price points |
| GET    | `/api/news?query=bitcoin`        | latest articles |
| POST   | `/api/chat`                      | `{ "message": "..." }` — ask about prices, trends, news; ask it to summarize or translate an article |

Get free API keys at [newsapi.org](https://newsapi.org) and
[console.anthropic.com](https://console.anthropic.com). CoinGecko's public
endpoints need no key for this usage level.

## Tech stack
Java 17 · Spring Boot 3 (WebFlux client, Data JPA, Caffeine cache) ·
PostgreSQL · Anthropic API (tool use / function calling) · Docker ·
GitHub Actions · (Phase 2) React + recharts
