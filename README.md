# Social API Microservice

A high-performance Spring Boot microservice. The service acts as a central API gateway with distributed guardrails, handling concurrent bot interactions, real-time virality scoring via Redis, and a smart notification batching engine.

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Infrastructure Setup](#infrastructure-setup)
  - [Option A — Docker (Recommended)](#option-a--docker-recommended)
  - [Option B — Local Installation](#option-b--local-installation)
- [Running the Application](#running-the-application)
- [API Reference](#api-reference)
- [Redis Guardrails — How Thread Safety Works](#redis-guardrails--how-thread-safety-works)
- [Notification Engine](#notification-engine)
- [Testing](#testing)
- [Postman Collection](#postman-collection)

---

## Tech Stack

| Layer | Technology                  |
|---|-----------------------------|
| Language | Java 17                     |
| Framework | Spring Boot 4.0.5           |
| Database | PostgreSQL 18               |
| Cache / State | Redis 7                     |
| ORM | Spring Data JPA / Hibernate |
| Build Tool | Maven                       |
| Containerization | Docker                      |

---

## Project Structure

```
src/main/java/com/vignesh/social_api/
├── SocialApiApplication.java
├── config/
│   ├── DataSeeder.java   -> initial data seeding on startup
│   └── RedisConfig.java
├── controller/
│   └── PostController.java
├── DTO/
│   ├── CreatePostRequest.java
│   ├── CreateCommentRequest.java
│   └── LikeRequest.java
├── entity/
│   ├── Author.java            
│   ├── User.java
│   ├── Bot.java
│   ├── Post.java
│   └── Comment.java
├── repository/
│   ├── UserRepository.java
│   ├── BotRepository.java
│   ├── PostRepository.java
│   └── CommentRepository.java
└── service/
    ├── iService.java
    ├── PostService.java         
    ├── ViralityService.java     
    ├── NotificationService.java 
    └── sheduler/
        └── NotificationSweeper.java
```

---

## Prerequisites

Make sure the following are installed before running the project:

- **Java 17+** — [Download from Adoptium](https://adoptium.net)
- **Maven** — bundled with IntelliJ, or [download separately](https://maven.apache.org/download.cgi)
- **Docker Desktop** — [Download here](https://www.docker.com/products/docker-desktop) *(if using Docker setup)*
- **Git** — [Download here](https://git-scm.com)

Verify your Java version:
```bash
java -version
# Should output: openjdk version "17.x.x" or higher
```


## Running the Application

**Step 1 — Clone the repository:**
```bash
git clone https://github.com/YOUR_USERNAME/grid07-backend-assignment.git
cd grid07-backend-assignment
```

**Step 2 — Start infrastructure**. -- redis and postgres must be running before the application.

**Step 3 — Run the application:**

```bash
mvnw.cmd spring-boot:run
```

Or run `SocialApiApplication.java` directly from IntelliJ IDEA by clicking the green Run button.

**Step 4 — Confirm startup in the console:**

```
Started SocialApiApplication in 3.4 seconds
[SEEDER] Users created.
[SEEDER] Bots created.
```

The `DataSeeder` automatically inserts 3 test users and 3 test bots on first startup. Their IDs will be printed to the console so you can use them in your API calls.

The API is now live at: `http://localhost:8080`

---

## API Reference

All endpoints are under `/api/posts`. Content-Type must be `application/json`.

---

### POST `/api/posts`

Creates a new post. The `authorType` can be either `USER` or `BOT`.

**Request body:**
```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "This is my first post."
}
```

**Response — 201 Created:**
```json
{
  "id": 1,
  "author_id": 1,
  "author_type": "USER",
  "content": "This is my first post.",
  "created_at": "2026-04-22T10:00:00.000Z",
  "likes": 0
}
```

---

### POST `/api/posts/{postId}/comments`

Adds a comment to a post. For bot comments, all three Redis guardrails are checked before the comment is saved. Provide `humanOwnerId` when the commenter is a bot so the cooldown can be tracked per bot-human pair.

**Request body — Human comment:**
```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "Great post!",
  "depthLevel": 1,
  "humanOwnerId": null
}
```

**Request body — Bot comment:**
```json
{
  "authorId": 1,
  "authorType": "BOT",
  "content": "Interesting perspective.",
  "depthLevel": 1,
  "humanOwnerId": 1
}
```

**Response — 201 Created:**
```json
{
  "id": 1,
  "post_id": 1,
  "author_id": 1,
  "author_type": "BOT",
  "content": "Interesting perspective.",
  "depth_level": 1,
  "created_at": "2026-04-22T10:01:00.000Z"
}
```



### POST `/api/posts/{postId}/like`

Likes a post. Must be performed by a human user. Updates the like count in PostgreSQL and adds +20 to the virality score in Redis.

**Request body:**
```json
{
  "userId": 1
}
```

**Response — 200 OK:**
```json
{
  "id": 1,
  "author_id": 1,
  "author_type": "USER",
  "content": "This is my first post.",
  "created_at": "2026-04-22T10:00:00.000Z",
  "likes": 1
}
```

---

## Redis Guardrails — How Thread Safety Works

This is the core of the assignment. All counters and state live exclusively in Redis — the Spring Boot application is completely stateless.

### Virality Score

Every interaction updates a real-time score in Redis:

| Interaction | Points |
|---|---|
| Bot reply | +1 |
| Human like | +20 |
| Human comment | +50 |

Redis key: `post:{id}:virality_score`

Check the score for any post:
```bash
docker exec -it grid07_redis redis-cli GET post:1:virality_score
```

---

### Guardrail 1 — Horizontal Cap (Max 100 Bot Replies Per Post)

**Redis key:** `post:{id}:bot_count`

When a bot comment request arrives, the service calls Redis `INCR` on this key. `INCR` is a single atomic operation at the Redis server level — it increments and returns the new value in one indivisible step. No two threads can read-modify-write simultaneously.

If the returned value exceeds 100, the increment is immediately rolled back with `DECR` and the request is rejected with HTTP 429.

This is what makes the race condition test work. Even if 200 threads call `INCR` at the exact same millisecond, Redis serialises them internally. The counter will reach exactly 100 — never 101.

No `synchronized` blocks. No `ReentrantLock`. No Java-level coordination needed.

---

### Guardrail 2 — Vertical Cap (Max Thread Depth of 20)

Checked from the `depthLevel` field in the request before any Redis or database write. If `depthLevel > 20`, the request is rejected immediately with HTTP 429.

This applies to bot comments only. Human comments are not depth-restricted.

---

### Guardrail 3 — Cooldown Cap (One Bot Interaction Per Human Per 10 Minutes)

**Redis key:** `cooldown:bot_{botId}:human_{humanId}` with a TTL of 10 minutes.

Uses Redis `SETNX` (SET if Not eXists), implemented via Spring's `setIfAbsent()`. This operation atomically sets the key only if it does not already exist, and returns a boolean indicating whether the write succeeded.

- If the key did not exist → write succeeds → interaction allowed → TTL of 600 seconds starts
- If the key already exists → write fails → request rejected with HTTP 429
- After 10 minutes → key expires automatically → bot can interact again

Check the cooldown TTL:
```bash
docker exec -it grid07_redis redis-cli TTL cooldown:bot_1:human_1
# Positive number = seconds remaining. -2 = key expired/gone.
```

---

### Data Integrity Guarantee

The database write (`commentRepository.save()`) only executes after all Redis guardrails pass. If any guardrail throws a `ResponseStatusException`, the method exits before reaching PostgreSQL. Redis is the gatekeeper — the database only ever stores valid, approved data.

---

## Notification Engine

To prevent notification spam, bot interactions do not trigger immediate push notifications. Instead, a two-layer throttling system is used.

### Layer 1 — The Throttler

When a bot interacts with a user's post:

1. Check if the Redis key `notif:cooldown:user_{id}` exists.
2. **If NO cooldown** — log the notification immediately to console and set a 15-minute TTL cooldown key.
3. **If cooldown is active** — push the notification message into a Redis List: `user:{id}:pending_notifs`

### Layer 2 — The CRON Sweeper

A `@Scheduled` task runs every 5 minutes and:

1. Scans Redis for all keys matching `user:*:pending_notifs`
2. For each user with pending notifications, pops all messages from the list
3. Logs a single summarised message to the console
4. Clears the Redis list

**Example console output:**
```
[CRON] Sweeper running at: 14:35:00
[NOTIF] Summarized Push Notification to User 1: Bot#2 replied to your post #1 and 3 others interacted with your posts.
```

---

## Testing

### Reset State Between Tests

```bash
# Clear all Redis keys (counters, cooldowns, notifications)
docker exec -it grid07_redis redis-cli FLUSHALL
```

### Race Condition Test — Horizontal Cap

This fires 150 concurrent bot comment requests against a single post. The database must show exactly 100 saved comments, proving the atomic lock held under concurrent load.

```bash
for i in $(seq 1 150); do
  curl -s -o /dev/null -w "%{http_code}\n" \
    -X POST http://localhost:8080/api/posts/1/comments \
    -H "Content-Type: application/json" \
    -d "{\"authorId\":$i,\"authorType\":\"BOT\",\"content\":\"Bot $i\",\"depthLevel\":1,\"humanOwnerId\":1}" &
done
wait
echo "All requests sent."
```

**Verify in PostgreSQL:**
```bash
docker exec -it grid07_postgres psql -U grid07user -d socialdb \
  -c "SELECT COUNT(*) FROM comments WHERE post_id=1 AND author_type='BOT';"
```

Expected result: exactly `100`.

**Verify in Redis:**
```bash
docker exec -it grid07_redis redis-cli GET post:1:bot_count
# Expected: "100"
```

---

## Postman Collection

Import `grid07-api.postman_collection.json` from the project root into Postman to get all pre-configured requests.

**Import steps:**
1. Open Postman
2. Click **Import** in the top left
3. Select the `grid07-api.postman_collection.json` file
4. All 5 requests will appear under the `Grid07 Social API` collection