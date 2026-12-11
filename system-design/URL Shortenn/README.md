
# URL Shortener System Design (Like Bitly)

## 1. Introduction

A URL Shortener is a service that converts long URLs into shorter, manageable URLs.

For example:

```text
Original URL:
https://www.example.com/products/category/mobile/iphone/details

Short URL:
https://bit.ly/aB12Cd
```

When a user opens the short URL, the service redirects them to the original URL.

The main goals are:
- Generate unique short URLs.
- Redirect users to the original URL quickly.
- Support a large number of URL creations and redirects.
- Maintain high availability and low latency.

---

## 2. Requirements

### 2.1 Functional Requirements

1. Create a short URL from a long URL.
2. Optionally support custom aliases.

   Example:
   `https://bit.ly/my-custom-link`

3. Optionally support URL expiration time.
4. Redirect users from the short URL to the original URL.
5. Associate shortened URLs with users.

### 2.2 Non-Functional Requirements

1. **Low latency**
    - Redirect should be completed quickly.
    - Target latency: approximately 200 ms or less.

2. **Scalability**
    - Support a large number of daily URL creations and redirects.
    - Handle high read traffic.

3. **Uniqueness**
    - Every short code must map to the correct original URL.
    - Avoid collisions.

4. **High availability**
    - The redirect service should remain available.

5. **Consistency**
    - A newly created short URL should eventually be available across the read infrastructure.
    - URL creation must prevent duplicate short-code assignments.

---

## 3. Core Entities

We mainly have three entities:

### 3.1 Original URL

The long URL submitted by the user.

Example:

```text
https://www.example.com/products/mobile/iphone
```

### 3.2 Short URL

The shortened version of the original URL.

Example:

```text
https://bit.ly/aB12Cd
```

### 3.3 User

The user who creates the shortened URL.

A user can create multiple short URLs.

---

## 4. Database Design

### 4.1 URL Table

| Column | Type | Description |
|---|---|---|
| shortCode | VARCHAR | Primary key |
| longUrl | TEXT | Original URL |
| expirationTime | TIMESTAMP | Optional expiration time |
| creationTime | TIMESTAMP | URL creation timestamp |
| userId | VARCHAR | User who created the URL |

Example record:

| shortCode | longUrl | userId |
|---|---|---|
| aB12Cd | https://example.com/products | user123 |

### 4.2 User Table

| Column | Type | Description |
|---|---|---|
| userId | VARCHAR | Primary key |
| name | VARCHAR | User name |
| email | VARCHAR | User email |

### 4.3 Database Considerations

- `shortCode` should have a unique constraint.
- Use an index on `shortCode` for fast lookups.
- Consider indexing `userId` for user-specific URL queries.
- Expired URLs should not redirect users to the original URL.
- Database replication can improve read scalability.
- Partitioning or sharding may be required as the dataset grows.

---

## 5. API Design

We need two primary APIs.

### 5.1 Create Short URL

**Endpoint**

```http
POST /urls
```

**Request**

```json
{
  "originalUrl": "https://www.example.com/products/mobile",
  "alias": "my-product",
  "expirationTime": "2027-01-01T00:00:00Z"
}
```

`alias` and `expirationTime` are optional.

**Response**

```json
{
  "shortUrl": "https://bit.ly/my-product",
  "shortCode": "my-product",
  "originalUrl": "https://www.example.com/products/mobile"
}
```

**Processing:**

1. Client sends the original URL.
2. API Gateway forwards the request to the Write Service.
3. Write Service validates the URL.
4. Generate a unique short code.
5. Check whether the code already exists.
6. Store the mapping in the database.
7. Return the shortened URL.

### 5.2 Redirect to Original URL

**Endpoint**

```http
GET /{shortCode}
```

Example:

```http
GET /aB12Cd
```

**Response**

```http
HTTP/1.1 302 Found
Location: https://www.example.com/products/mobile
```

**Processing:**

1. Client requests the short URL.
2. API Gateway forwards the request to the Read Service.
3. Read Service checks Redis cache.
4. If the short code exists in Redis, retrieve the original URL.
5. If it is not cached, fetch the mapping from the database.
6. Store the result in Redis.
7. Return an HTTP redirect to the original URL.

If the short code does not exist or has expired, return `404 Not Found` or an appropriate expired-link response.

---

## 6. High-Level Architecture

```text
                     +----------------+
                     |     Client     |
                     +----------------+
                             |
                             |
                     +----------------+
                     |   API Gateway  |
                     +----------------+
                         /         \
                        /           \
                       v             v
              +-------------+  +-------------+
              | Read Service|  | Write Service|
              +-------------+  +-------------+
                    |                |
                    |                |
               +---------+      +-------------+
               |  Redis  |      |   Global    |
               |  Cache  |      |   Counter   |
               +---------+      +-------------+
                    |                |
                    |                |
                    v                v
                 +----------------------+
                 |       Database       |
                 +----------------------+
```

### Main Components

#### 1. Client

- Sends requests to create short URLs.
- Opens short URLs to get redirected.

#### 2. API Gateway

- Entry point for client requests.
- Routes URL creation requests to the Write Service.
- Routes redirect requests to the Read Service.
- Can handle authentication, rate limiting, and request validation.

#### 3. Write Service

Responsible for creating short URLs.

Responsibilities:
- Validate the original URL.
- Generate a short code.
- Check for collisions.
- Save the URL mapping.
- Return the shortened URL.

#### 4. Read Service

Responsible for redirecting users.

Responsibilities:
- Receive the short code.
- Check Redis cache.
- Fetch the original URL from the database on a cache miss.
- Return an HTTP redirect.

#### 5. Redis Cache

Redis is used to reduce database reads.

The diagram uses a **read-through cache with LRU eviction**.

Example cache entry:

```text
Key   : shortCode
Value : longUrl

aB12Cd -> https://www.example.com/products/mobile
```

Benefits:
- Very fast lookup.
- Reduces database load.
- Frequently accessed URLs can remain cached.
- LRU eviction removes less frequently used entries when cache capacity is reached.

#### 6. Global Counter

The global counter generates incrementing numbers.

Example:

```text
1001
1002
1003
1004
```

These numbers can be converted into Base62 to create short codes.

The counter must be safe under concurrent requests. A distributed atomic counter or allocated ID ranges can be used.

#### 7. Database

Stores the permanent mapping between short codes and original URLs.

The database is the source of truth. Redis is only a cache.

---

## 7. Data Flow

### 7.1 URL Creation Flow

```text
Client
  |
  | POST /urls
  v
API Gateway
  |
  v
Write Service
  |
  | Validate original URL
  |
  | Generate short code
  |
  | Check uniqueness
  |
  v
Database
  |
  | Save shortCode -> longUrl
  |
  v
Return Short URL
```

Example:

```text
Original URL:
https://www.example.com/products/mobile

Generated short code:
aB12Cd

Short URL:
https://bit.ly/aB12Cd
```

### 7.2 URL Redirection Flow

```text
Client
  |
  | GET /aB12Cd
  v
API Gateway
  |
  v
Read Service
  |
  v
Redis Cache
  |
  | Cache Hit?
  |
  +---- Yes ----> Get original URL
  |
  +---- No -----> Database Lookup
                      |
                      v
                 Update Redis
                      |
                      v
                Get original URL
                      |
                      v
                HTTP 302 Redirect
                      |
                      v
                  Client
```

### Cache Hit

If the short code exists in Redis:

- Retrieve the original URL.
- Return the redirect response.
- No database lookup is required.

### Cache Miss

If the short code does not exist in Redis:

- Query the database.
- Retrieve the original URL.
- Store the mapping in Redis.
- Return the redirect response.

This reduces repeated database queries for popular URLs.

---

## 8. Short Code Generation Strategies

Generating a short and unique code is one of the most important parts of this system.

The diagram illustrates four possible approaches.

### 8.1 Prefix of the Long URL

Example:

```text
Original URL:
https://example.com/products/mobile

Generated code:
example
```

**Problem:**

Different URLs may have the same prefix.

This approach does not reliably guarantee uniqueness.

### 8.2 Random Number Generator

Generate a random number and convert it into Base62.

Base62 characters:

```text
0-9
a-z
A-Z
```

Total characters:

```text
10 + 26 + 26 = 62
```

Example:

```text
Random number: 123456
Base62 code: W7e
```

Advantages:
- Simple to implement.
- Short codes can be generated.

Disadvantages:
- Collisions are possible.
- Must check uniqueness before saving.
- Retry generation when a collision occurs.

### 8.3 Hashing the Long URL

Generate a hash of the original URL.

Example:

```text
longUrl
   |
   v
MD5 / SHA-256
   |
   v
Hash value
   |
   v
Base62 encoding
   |
   v
Short code
```

Example:

```text
Original URL:
https://example.com/products

Hash:
<hash-value>

Short code:
<base62-value>
```

Advantages:
- The same input can produce the same hash.
- Hashing is deterministic.

Disadvantages:
- Different URLs can have hash collisions.
- Truncating the hash increases collision risk.
- Identical URLs may need to be handled according to product requirements.

### 8.4 Counter-Based Generation (Recommended Option)

Use a globally unique incrementing ID.

Example:

```text
Counter:
1001
1002
1003
1004
```

Convert the number to Base62.

```text
1001 -> Base62 -> g9
1002 -> Base62 -> ga
1003 -> Base62 -> gb
```

Advantages:
- Unique IDs when the counter is correctly coordinated.
- No random collision retry is required.
- Fast generation.
- Easy to implement with an atomic ID generator.

Disadvantages:
- Sequential IDs can be predictable.
- A centralized counter can become a bottleneck.
- Distributed counter coordination is required.

**Important:** Sequential IDs can reveal approximate creation volume. If predictability is a concern, use sufficiently large IDs, obfuscation, or random allocation while preserving uniqueness.

---

## 9. Base62 Encoding

Base62 uses 62 characters:

```text
0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ
```

A numeric ID is converted into a Base62 string.

For example:

```text
Decimal ID: 1001

Base62 representation:
g9
```

The exact output depends on the chosen character ordering.

### Why Base62?

- Uses numbers and letters.
- Produces shorter strings than decimal representation.
- URLs remain compact.
- URL-safe when using an appropriate character set.

---

## 10. Collision Handling

A collision happens when two different URLs receive the same short code.

Example:

```text
URL A -> aB12Cd
URL B -> aB12Cd
```

The system must never overwrite the existing mapping.

### Handling Strategy

1. Generate a short code.
2. Attempt to insert it into the database.
3. Enforce a unique constraint on `shortCode`.
4. If insertion fails due to a duplicate key, generate another code.
5. Retry with a bounded number of attempts.
6. Return an error if generation repeatedly fails.

For counter-based IDs, uniqueness is guaranteed only if the ID generator itself guarantees globally unique IDs.

---

## 11. Database Storage Estimation

The diagram uses an illustrative estimate:

```text
Approximate storage per URL record = 500 bytes

Number of records = 1 billion

Storage:
500 bytes * 1 billion
= approximately 500 GB
```

This is a rough estimate, not an exact database size.

Actual storage depends on:
- URL length.
- Database row overhead.
- Indexes.
- Replication.
- Metadata.
- Storage engine.

For a production estimate, include these factors and account for future growth.

---

## 12. Read and Write Traffic

URL shorteners generally have significantly more redirect requests than URL creation requests.

For example, assume:

```text
Read requests  = 100 million / day
Write requests = 1 million / day
```

Approximate average request rates:

```text
Reads:
100,000,000 / 86,400
= approximately 1,157 requests/second

Writes:
1,000,000 / 86,400
= approximately 12 requests/second
```

Actual peak traffic can be much higher than the daily average.

### Optimization

Because reads are more frequent:

- Scale Read Services horizontally.
- Cache popular mappings in Redis.
- Use database read replicas.
- Keep the database as the source of truth.
- Monitor cache hit ratio and database latency.

---

## 13. Caching Strategy

Use Redis as a read-through cache.

### Cache Lookup

```text
GET shortCode
```

If found:

```text
Return longUrl
```

If not found:

```text
1. Query database.
2. Retrieve longUrl.
3. Store shortCode -> longUrl in Redis.
4. Return longUrl.
```

### Cache Expiration

For URLs with expiration times:
- Do not redirect after expiration.
- Ensure cached entries do not remain valid beyond the URL's expiration.
- Use a TTL on Redis entries where appropriate.

### LRU Eviction

LRU stands for Least Recently Used.

When Redis needs to remove entries due to memory pressure, less recently accessed entries can be evicted.

This helps retain frequently accessed URL mappings.

---

## 14. HTTP Redirect: 301 vs 302

Two common redirect responses are:

### 301 - Permanent Redirect

```http
HTTP/1.1 301 Moved Permanently
Location: https://example.com
```

- Indicates a permanent redirect.
- Browsers and intermediaries may cache the redirect.
- Can reduce repeated requests to the shortener.

### 302 - Temporary Redirect

```http
HTTP/1.1 302 Found
Location: https://example.com
```

- Indicates a temporary redirect.
- Gives the shortener more control over future redirects.
- Useful when links may be changed, disabled, or tracked.

The provided design uses **302 redirect**.

The choice depends on product requirements, caching behavior, and analytics needs.

---

## 15. Rate Limiting and Security

The shortener should protect both URL creation and redirect endpoints.

### Rate Limiting

Limit URL creation requests per user or IP address.

Example:

```text
POST /urls

Maximum:
100 requests per user per hour
```

The actual limit should be based on product requirements.

### Security Considerations

- Validate submitted URLs.
- Block malicious or disallowed destinations.
- Protect against phishing and malware links.
- Prevent abuse through automated URL creation.
- Avoid exposing predictable private identifiers.
- Use authentication for user-specific operations.
- Apply request-size limits.

---

## 16. Monitoring and Observability

Monitor the following metrics:

| Metric | Purpose |
|---|---|
| Redirect latency | Measure user experience |
| URL creation latency | Measure write performance |
| Redis cache hit ratio | Understand cache effectiveness |
| Database query latency | Identify database bottlenecks |
| Requests per second | Track traffic |
| Error rate | Identify failures |
| Collision retry count | Monitor code generation |
| Expired URL requests | Track expired-link behavior |

Use centralized logs, metrics, and distributed tracing to troubleshoot failures.

---

## 17. Potential Bottlenecks and Solutions

| Bottleneck | Solution |
|---|---|
| High redirect traffic | Horizontal scaling of Read Service |
| Too many database reads | Redis caching |
| Counter becomes a bottleneck | Distributed ID generation or ID range allocation |
| Database grows too large | Partitioning or sharding |
| Popular URL receives heavy traffic | Cache frequently accessed mappings |
| Redis becomes unavailable | Database fallback and cache recovery |
| Duplicate short codes | Unique database constraint and retry |
| Abuse of URL creation | Rate limiting and URL validation |

---

## 18. Trade-offs and Design Decisions

### Why separate Read and Write Services?

- Read and write traffic have different scaling requirements.
- Redirect traffic is usually much higher.
- Separate services allow independent scaling and optimization.

### Why Redis?

- Redirect requests need low-latency lookups.
- Popular URLs can be served without querying the database.
- It reduces database load.

### Why Base62?

- Compact representation.
- URL-friendly character set.
- Shorter codes than decimal IDs.

### Why use a database unique constraint?

Application-level checks alone are not enough when multiple requests execute concurrently.

A unique database constraint ensures that two requests cannot successfully insert the same short code.

### Why use 302?

It provides more control over redirect behavior than a permanently cacheable redirect.

---

## 19. Interview Summary

A URL Shortener converts long URLs into short codes and redirects users to the original URLs.

The architecture contains:

- **API Gateway:** Routes incoming requests.
- **Write Service:** Generates unique short codes and stores URL mappings.
- **Read Service:** Resolves short codes and redirects users.
- **Redis:** Caches frequently accessed URL mappings.
- **Database:** Stores the permanent URL mapping.
- **Global Counter:** Can generate unique numeric IDs that are converted to Base62.

The most important design considerations are:

1. Unique short-code generation.
2. Collision handling.
3. Low-latency redirects.
4. Read-heavy traffic optimization.
5. Redis caching.
6. Database scalability.
7. High availability and fault tolerance.

**Key interview point:** The most important part of this design is balancing fast redirects with reliable and unique short-code generation.
