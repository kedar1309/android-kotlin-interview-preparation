
# Yelp – End-to-End System Design

## 1. Introduction

Yelp is a local business discovery and review platform.

Users can:
- Discover nearby restaurants and businesses.
- Search businesses by name, category, and location.
- Filter by ratings, price, and distance.
- View business details, photos, operating hours, and reviews.
- Submit ratings and reviews.
- Save favorite businesses.
- Upload photos.
- Get business contact information and directions.

The primary objective is to build a scalable platform that supports location-based search, business discovery, and reliable review management.

### Design Approach

We will start with a relatively simple architecture:

- PostgreSQL as the primary database.
- PostGIS for geospatial queries.
- Database-level rating aggregation.
- Object storage for images.
- Stateless backend services.

We will introduce Redis, Elasticsearch, Kafka, and database sharding only when the scale and workload justify them.

---

# 2. Requirements

## 2.1 Functional Requirements

### Business Discovery
1. Search businesses by keyword.
2. Search businesses near the user's current location.
3. Search by business category.
4. Filter by rating.
5. Filter by price range.
6. Sort by distance, rating, or relevance.

### Business Details
1. View business name and description.
2. View address and contact information.
3. View operating hours.
4. View average rating and review count.
5. View business photos.

### Reviews and Ratings
1. Users can submit a review.
2. Users can rate a business from 1 to 5 stars.
3. Users can update their reviews.
4. Users can delete their reviews.
5. Users can view reviews from other customers.

### User Features
1. User registration and login.
2. View review history.
3. Save favorite businesses.
4. Remove saved businesses.

### Business Owner Features
1. Claim a business.
2. Update business information.
3. Update operating hours.
4. Upload business photos.
5. Respond to reviews.

## 2.2 Non-Functional Requirements

| Requirement | Description |
|---|---|
| Scalability | Support millions of users and businesses |
| Availability | Search and business details should remain available |
| Low latency | Target p95 search latency of 200–300 ms |
| Consistency | Review writes and rating updates should be atomic |
| Reliability | Avoid losing reviews and business updates |
| Security | Protect user data and business ownership |
| Performance | Efficient geographic search and filtering |

---

# 3. Capacity Estimation

These are illustrative assumptions for system design discussion, not actual Yelp traffic figures.

Assume:

- 50 million daily active users.
- 10 million business listings.
- 100 million searches per day.
- 2 million reviews per day.
- 5 million business detail requests per day.

## 3.1 Search Traffic

Daily searches:

100 million requests/day.

Average requests per second:

100,000,000 / 86,400

Approximately:

1,157 requests/second.

Assuming peak traffic is 5 times average:

Peak traffic:

Approximately 5,785 requests/second.

## 3.2 Review Traffic

2 million reviews per day.

Average:

2,000,000 / 86,400

Approximately:

23 reviews/second.

This indicates that the system is predominantly read-heavy.

## 3.3 Storage Estimation

Assume:

- 10 million businesses.
- 2 KB per business record.
- 100 million reviews.
- 1 KB per review record.

Business metadata:

10 million × 2 KB = 20 GB.

Review metadata:

100 million × 1 KB = 100 GB.

Total raw metadata:

Approximately 120 GB.

This excludes indexes, backups, replicas, and database overhead.

### Photo Storage

Assume:

- 100 million photos.
- 500 KB average compressed photo size.

100 million × 500 KB = 50 TB.

Photos should be stored in object storage instead of relational database rows.

---

# 4. High-Level Architecture

## 4.1 Architecture Diagram

```mermaid
flowchart TD
    A[Mobile App / Web App] --> B[Load Balancer / API Gateway]

    B --> C[Authentication Service]
    B --> D[Business Service]
    B --> E[Search Service]
    B --> F[Review Service]
    B --> G[Favorite Service]
    B --> H[Photo Service]

    C --> DB[(PostgreSQL Primary Database)]
    D --> DB
    E --> DB
    F --> DB
    G --> DB

    H --> DB
    H --> S3[Object Storage]

    S3 --> CDN[CDN]
    CDN --> A

    DB --> P[PostGIS Geospatial Extension]
```

## 4.2 Component Responsibilities

### 1. Mobile / Web Client

- Search nearby businesses.
- Display search results.
- Display business details.
- Submit reviews.
- Upload photos.
- Manage favorites.

### 2. Load Balancer / API Gateway

- Route requests to backend services.
- Authentication and authorization.
- Rate limiting.
- Request validation.
- API versioning.

### 3. Authentication Service

- User registration.
- Login.
- Token validation.
- Access control.

### 4. Business Service

- Create business listings.
- Update business details.
- Retrieve business details.
- Manage business hours.
- Manage business ownership.

### 5. Search Service

- Search by business name.
- Search by category.
- Search nearby businesses.
- Filter by rating and price.
- Sort by distance and relevance.

### 6. Review Service

- Create reviews.
- Update reviews.
- Delete reviews.
- Retrieve reviews.
- Update business rating aggregates through database transactions.

### 7. Favorite Service

- Save favorite businesses.
- Remove favorites.
- Retrieve saved businesses.

### 8. Photo Service

- Generate signed upload URLs.
- Validate uploaded photos.
- Store image metadata.
- Deliver photos through a CDN.

### 9. PostgreSQL

PostgreSQL is the primary source of truth.

It stores:

- Users.
- Businesses.
- Reviews.
- Ratings.
- Favorites.
- Business hours.
- Photo metadata.

PostGIS provides geospatial query capabilities.

### 10. Object Storage

Stores:

- Business photos.
- Review photos.
- Thumbnails.

The database stores image URLs and metadata, not image bytes.

---

# 5. Database Design

We will use PostgreSQL as the primary database.

## 5.1 User Table

```sql
CREATE TABLE users (
    user_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    profile_image_url TEXT,
    status VARCHAR(30) DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ DEFAULT NOW()
);
```

## 5.2 Business Table

```sql
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE businesses (
    business_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    phone VARCHAR(30),
    website TEXT,
    location GEOGRAPHY(POINT, 4326),
    price_level SMALLINT,
    rating_sum BIGINT DEFAULT 0,
    review_count BIGINT DEFAULT 0,
    average_rating DECIMAL(3,2) DEFAULT 0,
    status VARCHAR(30) DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),

    CHECK (price_level BETWEEN 1 AND 4),
    CHECK (rating_sum >= 0),
    CHECK (review_count >= 0)
);
```

The location column stores latitude and longitude.

Example:

```sql
UPDATE businesses
SET location = ST_SetSRID(
    ST_MakePoint(-83.1, 40.1),
    4326
)::geography
WHERE business_id = 101;
```

Note: `ST_MakePoint` accepts longitude first, then latitude.

## 5.3 Review Table

```sql
CREATE TABLE reviews (
    review_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    business_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating SMALLINT NOT NULL,
    review_text TEXT,
    status VARCHAR(30) DEFAULT 'PUBLISHED',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),

    FOREIGN KEY (business_id)
        REFERENCES businesses(business_id),

    FOREIGN KEY (user_id)
        REFERENCES users(user_id),

    CHECK (rating BETWEEN 1 AND 5),

    UNIQUE (business_id, user_id)
);
```

The unique constraint represents the product rule that one user can have one review per business.

If multiple reviews per user are allowed, remove this constraint and use a different idempotency strategy.

## 5.4 Business Hours Table

```sql
CREATE TABLE business_hours (
    business_id BIGINT NOT NULL,
    day_of_week SMALLINT NOT NULL,
    opening_time TIME,
    closing_time TIME,
    is_closed BOOLEAN DEFAULT FALSE,

    PRIMARY KEY (business_id, day_of_week),

    FOREIGN KEY (business_id)
        REFERENCES businesses(business_id)
);
```

Store the business's timezone in the business record so operating hours are interpreted correctly.

For overnight opening hours, the representation needs to support intervals crossing midnight.

## 5.5 Business Photos Table

```sql
CREATE TABLE business_photos (
    photo_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    business_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    image_url TEXT NOT NULL,
    thumbnail_url TEXT,
    status VARCHAR(30) DEFAULT 'PENDING',
    created_at TIMESTAMPTZ DEFAULT NOW(),

    FOREIGN KEY (business_id)
        REFERENCES businesses(business_id),

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);
```

## 5.6 Favorites Table

```sql
CREATE TABLE favorites (
    user_id BIGINT NOT NULL,
    business_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),

    PRIMARY KEY (user_id, business_id),

    FOREIGN KEY (user_id)
        REFERENCES users(user_id),

    FOREIGN KEY (business_id)
        REFERENCES businesses(business_id)
);
```

---

# 6. Database Indexing

Indexes are important for search and retrieval performance.

## 6.1 Business Indexes

```sql
CREATE INDEX idx_business_status
ON businesses(status);
```

Geospatial index:

```sql
CREATE INDEX idx_business_location
ON businesses
USING GIST(location);
```

Business name search:

```sql
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_business_name_trgm
ON businesses
USING GIN(name gin_trgm_ops);
```

## 6.2 Review Indexes

Retrieve reviews for a business:

```sql
CREATE INDEX idx_reviews_business_created
ON reviews(business_id, created_at DESC);
```

Retrieve reviews by user:

```sql
CREATE INDEX idx_reviews_user_created
ON reviews(user_id, created_at DESC);
```

The unique constraint on `(business_id, user_id)` already creates an index for that lookup pattern.

---

# 7. API Design

## 7.1 Search Businesses

```http
GET /v1/businesses/search
```

Query parameters:

```text
latitude
longitude
radius
term
category
minRating
maxPrice
sortBy
pageSize
cursor
```

Example:

```http
GET /v1/businesses/search?latitude=40.1&longitude=-83.1&radius=5000&term=pizza&minRating=4
```

Response:

```json
{
  "businesses": [
    {
      "businessId": 101,
      "name": "Pizza House",
      "rating": 4.5,
      "reviewCount": 250,
      "priceLevel": 2,
      "distanceMeters": 1200
    }
  ],
  "nextCursor": null
}
```

## 7.2 Get Business Details

```http
GET /v1/businesses/{businessId}
```

Response:

```json
{
  "businessId": 101,
  "name": "Pizza House",
  "description": "Local Italian restaurant",
  "address": "123 Main Street",
  "phone": "555-123-4567",
  "averageRating": 4.5,
  "reviewCount": 250,
  "priceLevel": 2,
  "businessHours": [],
  "photos": []
}
```

## 7.3 Get Business Reviews

```http
GET /v1/businesses/{businessId}/reviews?pageSize=20&cursor=abc
```

Response:

```json
{
  "reviews": [
    {
      "reviewId": 1001,
      "userId": 501,
      "rating": 5,
      "reviewText": "Excellent food and service",
      "createdAt": "2026-12-10T10:00:00Z"
    }
  ],
  "nextCursor": null
}
```

## 7.4 Create Review

```http
POST /v1/businesses/{businessId}/reviews
```

Request:

```json
{
  "rating": 5,
  "reviewText": "Excellent food and service"
}
```

The user ID must come from the authenticated identity, not from a trusted request-body field.

Response:

```json
{
  "reviewId": 1001,
  "businessId": 101,
  "rating": 5,
  "status": "PUBLISHED"
}
```

## 7.5 Update Review

```http
PUT /v1/reviews/{reviewId}
```

Request:

```json
{
  "rating": 4,
  "reviewText": "Updated review"
}
```

Only the review owner can update the review.

## 7.6 Delete Review

```http
DELETE /v1/reviews/{reviewId}
```

Use soft deletion if review moderation and audit history are required.

## 7.7 Add Favorite

```http
PUT /v1/users/me/favorites/{businessId}
```

## 7.8 Remove Favorite

```http
DELETE /v1/users/me/favorites/{businessId}
```

## 7.9 Upload Photo

```http
POST /v1/businesses/{businessId}/photos/upload-url
```

Response:

```json
{
  "photoId": 1001,
  "uploadUrl": "https://object-storage/signed-upload-url"
}
```

The client uploads directly to object storage using the signed URL.

---

# 8. Deep Dive: Location-Based Search

Location-based search is one of the most important features of Yelp.

Example:

A user wants to find restaurants within 5 km of their current location.

We need to efficiently find businesses close to the user's coordinates.

## 8.1 Geospatial Search Using PostGIS

PostGIS provides geospatial data types and indexes.

We store each business location as:

```sql
GEOGRAPHY(POINT, 4326)
```

Create a spatial index:

```sql
CREATE INDEX idx_business_location
ON businesses
USING GIST(location);
```

## 8.2 Search Query

Find restaurants within 5 km:

```sql
SELECT
    business_id,
    name,
    average_rating,
    review_count,
    price_level,
    ST_Distance(
        location,
        ST_SetSRID(
            ST_MakePoint(-83.1, 40.1),
            4326
        )::geography
    ) AS distance_meters
FROM businesses
WHERE
    status = 'ACTIVE'
    AND ST_DWithin(
        location,
        ST_SetSRID(
            ST_MakePoint(-83.1, 40.1),
            4326
        )::geography,
        5000
    )
ORDER BY distance_meters ASC
LIMIT 20;
```

`ST_DWithin` uses the spatial index to identify nearby candidates efficiently.

`ST_Distance` calculates the distance for the returned candidates.

## 8.3 Search by Category and Rating

We can add filters:

```sql
SELECT
    business_id,
    name,
    average_rating,
    review_count
FROM businesses
WHERE
    status = 'ACTIVE'
    AND average_rating >= 4.0
    AND price_level <= 2
    AND ST_DWithin(
        location,
        ST_SetSRID(
            ST_MakePoint(-83.1, 40.1),
            4326
        )::geography,
        5000
    )
ORDER BY average_rating DESC
LIMIT 20;
```

For category filtering, add a business-category relationship table and join it to the search query.

## 8.4 Search by Keyword

For simple keyword search, PostgreSQL supports:

- Full-text search.
- Trigram indexes.
- Case-insensitive matching.

For more advanced relevance ranking, typo tolerance, autocomplete, and complex search, we can later introduce Elasticsearch or OpenSearch.

---

# 9. Deep Dive: Rating Aggregation at Database Level

We do not need a separate Rating Aggregator service initially.

The Review Service will update the review and the business rating aggregate in one database transaction.

## 9.1 Why Maintain Rating Sum and Review Count?

Instead of calculating the average from every review whenever a business is requested, maintain:

```text
rating_sum
review_count
average_rating
```

Formula:

```text
average_rating = rating_sum / review_count
```

Example:

```text
Rating Sum = 420
Review Count = 100

Average Rating = 420 / 100

Average Rating = 4.20
```

When a new 5-star review arrives:

```text
New Rating Sum = 420 + 5 = 425

New Review Count = 100 + 1 = 101

New Average = 425 / 101 = 4.21
```

## 9.2 Review Creation Flow

```mermaid
flowchart TD
    A[User submits review] --> B[Review Service]
    B --> C[Authenticate user]
    C --> D[Validate rating and business]
    D --> E[Begin DB Transaction]
    E --> F[Insert Review]
    F --> G[Update Business Rating Sum]
    G --> H[Update Review Count]
    H --> I[Calculate Average Rating]
    I --> J[Commit Transaction]
    J --> K[Return Success]

    F -->|Insert failure| L[Rollback]
    G -->|Update failure| L
    H -->|Update failure| L
```

## 9.3 SQL Transaction

```sql
BEGIN;

INSERT INTO reviews (
    business_id,
    user_id,
    rating,
    review_text
)
VALUES (
    101,
    501,
    5,
    'Excellent food!'
);

UPDATE businesses
SET
    rating_sum = rating_sum + 5,
    review_count = review_count + 1,
    average_rating =
        (rating_sum + 5)::DECIMAL /
        (review_count + 1)
WHERE business_id = 101;

COMMIT;
```

The insert and aggregate update are committed together.

If either operation fails, the transaction rolls back.

The unique constraint prevents duplicate reviews for the same user and business.

In a production implementation, handle duplicate-key errors and retries without applying the aggregate update twice.

## 9.4 Review Update Flow

Suppose a user changes a rating:

```text
Old rating = 3
New rating = 5

Difference = 5 - 3 = 2
```

The aggregate adjustment is:

```text
rating_sum = rating_sum + 2

review_count remains unchanged
```

The review update and business aggregate update must happen in the same transaction.

Use row locking or an appropriate transaction strategy to prevent concurrent updates to the same review from being applied incorrectly.

## 9.5 Review Delete Flow

When a review is deleted:

```text
rating_sum = rating_sum - old_rating

review_count = review_count - 1
```

Recalculate the average.

If review count becomes zero:

```text
average_rating = 0
```

For soft deletion, adjust the aggregate only when the review changes from included to excluded from the published rating calculation.

## 9.6 Database-Level Aggregation Trade-off

Advantages:

- Simple architecture.
- No Kafka required initially.
- No separate Rating Aggregator service.
- Strong consistency between review and aggregate.
- Atomic transaction.

Disadvantages:

- Every review updates the business row.
- A very popular business may become a write hotspot.
- Review writes and aggregate updates are coupled.
- Large-scale write throughput may become a bottleneck.

For initial and moderate scale, this is a reasonable design.

At very high scale, we can move to asynchronous aggregation.

---

# 10. Deep Dive: Business Ranking

Finding nearby businesses is not enough.

We need to return the most relevant businesses first.

Potential ranking signals:

1. Text relevance.
2. Distance.
3. Average rating.
4. Review count.
5. Popularity.
6. User preferences.

## 10.1 Simple Ranking Formula

```text
Final Score =
    W1 * Text Relevance
  + W2 * Rating Score
  + W3 * Distance Score
  + W4 * Popularity Score
```

All signals should be normalized before combining.

The weights can be tuned through offline evaluation and online experiments.

## 10.2 Why Not Sort Only by Rating?

Example:

```text
Restaurant A:
Rating = 5.0
Reviews = 2

Restaurant B:
Rating = 4.7
Reviews = 1,500
```

Restaurant A has only two reviews.

Its rating may not be as reliable as Restaurant B's rating.

We can use a Bayesian weighted rating:

```text
Weighted Rating =
    (v / (v + m)) * R
    +
    (m / (v + m)) * C
```

Where:

- R = business average rating.
- v = number of reviews.
- m = minimum review count threshold.
- C = overall average rating.

This reduces the impact of a very small number of reviews.

## 10.3 Distance Score

A simple distance score:

```text
Distance Score = 1 / (1 + distanceInKm)
```

A closer business receives a higher score.

The actual ranking model should be tuned against real user behavior.

---

# 11. Deep Dive: Photo Upload and Storage

Images should not be stored directly in PostgreSQL.

Use object storage.

## 11.1 Upload Flow

```mermaid
sequenceDiagram
    participant Client
    participant API as Photo Service
    participant Storage as Object Storage
    participant DB as PostgreSQL
    participant CDN

    Client->>API: Request upload URL
    API->>API: Validate user and business
    API-->>Client: Return signed upload URL
    Client->>Storage: Upload image directly
    Storage-->>Client: Upload successful
    Client->>API: Confirm upload
    API->>DB: Save photo metadata
    API-->>Client: Return photo details
    Client->>CDN: Load approved image
    CDN-->>Client: Deliver image
```

## 11.2 Why Object Storage?

- Handles large files.
- Cost-effective.
- Highly durable.
- Separates image traffic from application servers.

## 11.3 Why CDN?

- Faster image delivery.
- Reduced object-storage traffic.
- Better global performance.
- Supports image caching.

## 11.4 Photo Security

- Validate file type and size.
- Generate signed upload URLs.
- Scan uploaded files.
- Moderate inappropriate images.
- Restrict access to unapproved photos.

---

# 12. Deep Dive: Caching

Initially, we can serve requests directly from PostgreSQL.

As traffic increases, introduce Redis.

## 12.1 What Should We Cache?

- Popular business details.
- Frequently accessed reviews.
- Common search results.
- Business rating aggregates.

Example:

```text
Key:
business:101

Value:
{
    "name": "Pizza House",
    "averageRating": 4.5,
    "reviewCount": 250
}
```

## 12.2 Cache-Aside Flow

```mermaid
flowchart TD
    A[Client Request] --> B[Business Service]
    B --> C{Redis Cache Hit?}

    C -->|Yes| D[Return Cached Data]

    C -->|No| E[Query PostgreSQL]
    E --> F[Store Result in Redis]
    F --> D
```

## 12.3 Cache Invalidation

When business details or reviews change:

1. Update PostgreSQL.
2. Invalidate the corresponding Redis cache entry.
3. The next request loads the latest data from PostgreSQL.

Use short TTLs and appropriate invalidation rules.

Avoid caching user-specific results under shared keys.

---

# 13. Deep Dive: Pagination

Search results can contain thousands of businesses.

Offset pagination:

```http
GET /businesses/search?page=5&pageSize=20
```

can become expensive for large offsets.

Use cursor-based pagination.

Example:

```http
GET /businesses/search?pageSize=20&cursor=abc123
```

The cursor can contain:

- Last distance or ranking score.
- Last business ID as a tie-breaker.
- Search context or snapshot information.

Use deterministic sorting so the next page does not repeat or skip results unnecessarily.

---

# 14. Scaling Strategy

We will scale the system gradually.

## Stage 1: Single Primary Database

```text
Clients
   |
   v
API Gateway
   |
   v
Backend Services
   |
   v
PostgreSQL Primary
```

PostgreSQL handles:

- Business data.
- Reviews.
- Rating aggregation.
- Favorites.
- Business hours.
- Location queries.

This is the initial architecture.

## Stage 2: Add Read Replicas

```text
                +----------------+
                | API Gateway    |
                +----------------+
                        |
                +-------+-------+
                |               |
                v               v
             Writes           Reads
                |               |
                v               v
         PostgreSQL         Read Replica
           Primary
```

Writes go to the primary.

Read-heavy requests can go to replicas.

Important: Replicas can lag behind the primary. Route read-your-writes requests to the primary when needed.

## Stage 3: Add Redis

Cache frequently accessed businesses and common searches.

This reduces database reads.

## Stage 4: Add Elasticsearch / OpenSearch

Introduce a dedicated search engine when:

- Full-text search becomes complex.
- Typo tolerance is required.
- Search ranking becomes sophisticated.
- Search traffic exceeds PostgreSQL's practical capacity.
- Search queries impact transactional database performance.

## Stage 5: Add Kafka

Introduce event streaming when:

- Multiple downstream services need review events.
- Rating updates need asynchronous processing.
- Notifications and search indexing need independent consumers.
- Synchronous database transactions become a bottleneck.

Use the transactional outbox pattern to reliably publish database changes.

## Stage 6: Database Partitioning or Sharding

If a single database cannot meet throughput, storage, or latency requirements, consider:

- Partitioning reviews by business ID or time.
- Sharding by a suitable access-pattern key.
- Geographic partitioning for business discovery.

The shard key must support both data distribution and important queries.

---

# 15. Failure Scenarios

## 15.1 PostgreSQL Is Unavailable

- Retry transient failures with bounded backoff.
- Return controlled errors for unavailable operations.
- Use backups and point-in-time recovery.
- Use managed database failover where available.

The primary database is the source of truth, so writes must not be acknowledged before they are durably committed.

## 15.2 Photo Storage Is Unavailable

- Keep photo metadata and upload status.
- Retry failed uploads.
- Do not mark an image as successfully published before upload and validation complete.

## 15.3 Redis Is Unavailable

Redis is optional in the initial architecture.

If introduced later:
- Fall back to PostgreSQL.
- Apply connection limits.
- Use circuit breakers.
- Protect the database from a sudden cache-miss storm.

## 15.4 Search Becomes Slow

- Inspect query plans.
- Verify spatial and relational indexes.
- Limit result size.
- Use cursor pagination.
- Add read replicas or a dedicated search engine when justified.

## 15.5 Concurrent Review Submissions

The database transaction and unique constraint protect the aggregate and review data.

If two users submit reviews simultaneously:

- Both review rows can be inserted.
- The business aggregate row is updated atomically.
- PostgreSQL serializes conflicting row updates.
- The resulting count and rating sum remain correct.

---

# 16. Security

### Authentication
- OAuth 2.0 or another secure authentication mechanism.
- Secure access-token validation.
- Short-lived access tokens.

### Authorization
- Users can update only their own reviews.
- Business owners can update only authorized listings.
- Administrators have separate moderation permissions.

### API Protection
- Rate limiting.
- Input validation.
- Request-size limits.
- SQL injection protection through parameterized queries.
- Abuse detection.

### Data Protection
- TLS for network traffic.
- Encryption at rest.
- Secure secret management.
- Avoid logging sensitive user information.

---

# 17. Monitoring and Observability

Monitor:

| Metric | Purpose |
|---|---|
| Search p50 / p95 / p99 latency | Search performance |
| Search requests per second | Capacity |
| Database CPU and memory | Database health |
| Database connection count | Connection pressure |
| Slow query count | Query optimization |
| Spatial query latency | Geographic search performance |
| Review creation success rate | Write reliability |
| Rating update failures | Aggregate correctness |
| Photo upload failures | Media reliability |
| Cache hit ratio | Cache effectiveness, if Redis is added |

Use centralized logs, metrics, distributed tracing, and alerting.

---

# 18. Complete End-to-End User Flows

## Flow A: Search Nearby Businesses

```mermaid
sequenceDiagram
    participant User
    participant Client
    participant Gateway
    participant Search as Search Service
    participant DB as PostgreSQL

    User->>Client: Search restaurants nearby
    Client->>Gateway: GET /businesses/search
    Gateway->>Search: Forward request
    Search->>DB: Execute PostGIS query
    DB-->>Search: Nearby businesses
    Search->>Search: Apply filters and ranking
    Search-->>Gateway: Search results
    Gateway-->>Client: Return results
    Client-->>User: Display businesses
```

## Flow B: View Business Details

```mermaid
sequenceDiagram
    participant User
    participant Client
    participant Gateway
    participant Business as Business Service
    participant DB as PostgreSQL

    User->>Client: Open business
    Client->>Gateway: GET /businesses/101
    Gateway->>Business: Forward request
    Business->>DB: Fetch business details
    DB-->>Business: Business, rating, hours
    Business->>DB: Fetch photos metadata
    DB-->>Business: Photo URLs
    Business-->>Gateway: Business details
    Gateway-->>Client: Return response
    Client-->>User: Display business page
```

## Flow C: Submit a Review

```mermaid
sequenceDiagram
    participant User
    participant Client
    participant Gateway
    participant Review as Review Service
    participant DB as PostgreSQL

    User->>Client: Submit 5-star review
    Client->>Gateway: POST /businesses/101/reviews
    Gateway->>Review: Forward authenticated request
    Review->>Review: Validate user and review
    Review->>DB: Begin transaction
    Review->>DB: Insert review
    Review->>DB: Update rating sum and count
    Review->>DB: Calculate average rating
    Review->>DB: Commit transaction
    DB-->>Review: Commit successful
    Review-->>Gateway: Review created
    Gateway-->>Client: Success response
    Client-->>User: Display submitted review
```

## Flow D: Upload Business Photo

```mermaid
sequenceDiagram
    participant Client
    participant Photo as Photo Service
    participant Storage as Object Storage
    participant DB as PostgreSQL

    Client->>Photo: Request upload URL
    Photo-->>Client: Signed upload URL
    Client->>Storage: Upload image
    Storage-->>Client: Upload successful
    Client->>Photo: Confirm upload
    Photo->>DB: Save photo metadata
    DB-->>Photo: Metadata saved
    Photo-->>Client: Photo created
```

---

# 19. Interview Trade-offs

## Why start with one primary database?

- Simpler architecture.
- Lower operational overhead.
- Strong transactional guarantees.
- Easier debugging.
- Database supports both transactional and basic geospatial queries.

## Why use database-level rating aggregation?

- Review and rating update happen in one transaction.
- No need for Kafka initially.
- Avoids eventual consistency between reviews and ratings.
- Reduces infrastructure complexity.

## Why PostgreSQL with PostGIS?

- Relational data support.
- ACID transactions.
- Spatial indexes.
- Geographic distance queries.
- Full-text search capabilities.

## Why not Elasticsearch initially?

PostgreSQL can support the initial search requirements.

A separate search engine introduces synchronization and operational complexity.

Introduce it when advanced search and traffic justify it.

## Why not Kafka initially?

A synchronous transaction is sufficient for review creation and rating aggregation at the initial scale.

Kafka becomes useful when multiple asynchronous consumers and high-throughput event processing are required.

## What is the main scaling bottleneck?

The business row can become a write hotspot when many users review the same popular business.

At high scale, move rating aggregation to an asynchronous design with event processing and periodic reconciliation.

---

# 20. Common Interview Follow-Up Questions

1. How do you find businesses within 5 km of a user?
2. Why use PostGIS?
3. How does a spatial index work?
4. What happens when a business is near a geographic boundary?
5. How do you rank nearby businesses?
6. Why should we not sort only by rating?
7. How do you calculate average ratings?
8. How do you avoid lost updates?
9. How do you handle concurrent reviews?
10. What happens if a user changes a review from 3 stars to 5 stars?
11. What happens if a review is deleted?
12. Why use a single primary database initially?
13. When would you introduce Redis?
14. When would you introduce Elasticsearch?
15. When would you introduce Kafka?
16. How would you handle a popular business with millions of reviews?
17. How would you shard the review table?
18. How do you store and deliver millions of photos?
19. How do you prevent fake reviews?
20. How do you handle database failure?

---

# 21. Final Architecture Summary

| Component | Initial Technology | Responsibility |
|---|---|---|
| Client | Android / iOS / Web | User experience |
| API Gateway | Load Balancer / Gateway | Routing and authentication |
| Business Service | Kotlin / Java | Business metadata |
| Search Service | Kotlin / Java | Business search |
| Review Service | Kotlin / Java | Reviews and rating updates |
| Favorite Service | Kotlin / Java | Saved businesses |
| Photo Service | Kotlin / Java | Photo upload |
| Primary Database | PostgreSQL | Source of truth |
| Geospatial | PostGIS | Location search |
| Photo Storage | Object Storage | Image storage |
| CDN | CDN service | Image delivery |

### Key Design Decisions

1. PostgreSQL is the single primary source of truth.
2. PostGIS handles nearby business searches.
3. Rating sum and review count are maintained in the database.
4. Review creation and rating aggregation use one transaction.
5. Photos are stored in object storage.
6. Redis, Elasticsearch, Kafka, and sharding are future scaling options, not initial requirements.

### Final Interview Explanation

Yelp is a read-heavy location-based discovery platform.

I would initially build it using stateless backend services and one PostgreSQL primary database with PostGIS.

Business discovery is handled through geospatial queries. Reviews are stored transactionally, and the rating sum, review count, and average rating are updated in the same database transaction.

Photos are stored in object storage and delivered through a CDN.

As the system grows, I would introduce read replicas, Redis caching, a dedicated search engine, and Kafka for asynchronous processing.

The main engineering challenges are:

- Efficient geospatial search.
- Business ranking.
- Reliable review and rating updates.
- Handling popular-business write hotspots.
- Scaling read-heavy traffic.
- Photo storage and delivery.
