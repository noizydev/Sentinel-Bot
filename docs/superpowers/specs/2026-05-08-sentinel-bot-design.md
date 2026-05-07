# Sentinel Bot — Design Specification
**Date:** 2026-05-08  
**Status:** Approved  
**Course:** Pemrograman Berorientasi Objek (PBO)

---

## 1. Overview

Sentinel Bot adalah layanan Discord Security Bot berbasis subscription SaaS. User login via Discord OAuth2, berlangganan per Discord server, dan bot melakukan moderasi otomatis selama subscription aktif.

**Tujuan utama**: Demonstrasi konsep OOP Java Spring Boot sesuai rubric PBO.

---

## 2. Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React TypeScript, dark mode SaaS UI |
| Backend | Java Spring Boot, REST API, JWT, Discord OAuth2 |
| Database | MySQL via Spring JPA |
| Bot | Discord.js (Node.js) |
| Real-time | Spring WebSocket (STOMP) |

---

## 3. Architecture: Faithful SVG Adaptation

Mengikuti class diagram `SentinelBot.svg` hampir 1:1. Controller class hierarchy dipertahankan; return type disesuaikan dari Thymeleaf `String/Model` ke `ResponseEntity<T>` untuk REST API.

### Project Structure

```
/Sentinel-Bot
├── /backend
│   └── src/main/java/id/gobot/sentinel/
│       ├── config/
│       │   ├── SecurityConfig.java
│       │   ├── WebConfig.java
│       │   ├── WebSocketConfig.java
│       │   └── WebSocketSecurityConfig.java
│       ├── controller/
│       │   ├── auth/
│       │   │   ├── AccountAuthentication.java      (abstract)
│       │   │   ├── LoginAccount.java
│       │   │   └── ManageAccount.java
│       │   ├── server/
│       │   │   ├── ServerManagement.java           (abstract)
│       │   │   ├── ServerNonSubsDashboard.java
│       │   │   └── ServerSubsDashboard.java
│       │   └── dashboard/
│       │       ├── ServerDashboard.java             (abstract)
│       │       ├── SubsDashboard.java
│       │       └── NonSubsDashboard.java
│       ├── payment/
│       │   ├── BaseServerSubsPayment.java           (abstract)
│       │   ├── SuccessfullServerSubsPayment.java
│       │   └── FailureServerSubsPayment.java
│       ├── socket/
│       │   ├── BaseSocket.java                      (abstract)
│       │   ├── DiscordSocket.java
│       │   └── ViolationSocket.java
│       ├── model/
│       │   ├── User.java
│       │   ├── Token.java
│       │   ├── AuthUser.java
│       │   ├── DiscordUserResponse.java
│       │   ├── UserMessage.java
│       │   ├── server/
│       │   │   ├── Server.java                      (abstract)
│       │   │   ├── ServerSubscribe.java
│       │   │   └── ServerNonSubscribe.java
│       │   └── violation/
│       │       ├── Violation.java                   (abstract)
│       │       ├── Minor.java
│       │       ├── Medium.java
│       │       └── Major.java
│       ├── entity/
│       │   └── SubsServer.java
│       ├── repository/
│       │   ├── ViolationRepo.java                   (interface extends JpaRepository)
│       │   └── ServerSubsRepo.java                  (interface extends JpaRepository)
│       ├── interfaces/
│       │   ├── AuthenticationInterface.java
│       │   ├── ServerManagementInterface.java
│       │   ├── ServerDashboardInterface.java
│       │   ├── ServerSubsPaymentInterface.java
│       │   ├── SocketInterface.java
│       │   ├── ViolationInterface.java
│       │   ├── ViolationSocketInterface.java
│       │   └── FilterStrategy.java                  (added for bot filter pipeline)
│       ├── exception/
│       │   ├── SubscriptionExpiredException.java
│       │   ├── ServerNotFoundException.java
│       │   ├── UnauthorizedServerAccessException.java
│       │   └── FilterValidationException.java
│       ├── dto/
│       │   ├── request/
│       │   └── response/
│       └── service/
│           ├── SubscriptionService.java
│           ├── ViolationService.java
│           └── FilterService.java
│
├── /frontend
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── hooks/
│       ├── services/
│       └── types/
│
├── /bot
│   └── src/
│       ├── events/
│       ├── filters/
│       │   ├── BadwordsFilter.ts
│       │   └── WhitelistFilter.ts
│       └── api/
│
└── /docs
    └── superpowers/specs/
```

---

## 4. OOP Concept Mapping

### 4.1 Encapsulation
Semua field di-`private`. Akses hanya melalui getter/setter yang di-generate atau ditulis manual. Contoh: `Violation.id`, `User.username`, `SubsServer.endTimestamp`.

### 4.2 Abstract Classes (7 abstract classes)
| Class | Package | Purpose |
|-------|---------|---------|
| `AccountAuthentication` | controller/auth | Base untuk auth controllers |
| `ServerManagement` | controller/server | Base untuk server management controllers |
| `ServerDashboard` | controller/dashboard | Base untuk dashboard controllers |
| `BaseSocket` | socket | Base untuk WebSocket handlers |
| `BaseServerSubsPayment` | payment | Base untuk payment callback controllers |
| `Violation` | model/violation | Base untuk violation severity models |
| `Server` | model/server | Base untuk subscribed/non-subscribed server |

### 4.3 Interfaces
| Interface | Purpose |
|-----------|---------|
| `AuthenticationInterface` | Contract untuk auth controller |
| `ServerManagementInterface` | Contract untuk server management |
| `ServerDashboardInterface` | Contract untuk dashboard |
| `ServerSubsPaymentInterface` | Contract untuk payment callbacks |
| `SocketInterface` | Contract untuk WebSocket handlers |
| `ViolationInterface` | Contract: kickMember(), banMember(), timeoutMember() |
| `ViolationSocketInterface` | Contract untuk violation WebSocket |
| `ViolationRepo` | JpaRepository extension untuk violations |
| `ServerSubsRepo` | JpaRepository extension untuk subscriptions |
| `FilterStrategy` | Contract untuk filter pipeline di bot |

### 4.4 Inheritance Hierarchy
```
AccountAuthentication (abstract) implements AuthenticationInterface
    ├── LoginAccount         → /auth/login, /auth/callback
    └── ManageAccount        → /auth/me, /auth/token, /auth/refresh

ServerManagement (abstract) implements ServerManagementInterface
    ├── ServerNonSubsDashboard  → /servers/subscribe, /servers list
    └── ServerSubsDashboard     → /servers/bot/add, /servers/remove

ServerDashboard (abstract) implements ServerDashboardInterface
    ├── SubsDashboard           → whitelist, badwords, logs, punishment
    └── NonSubsDashboard        → history logs only

BaseServerSubsPayment (abstract) implements ServerSubsPaymentInterface
    ├── SuccessfullServerSubsPayment  → /payment/success callback
    └── FailureServerSubsPayment      → /payment/failure, /payment/cancel

BaseSocket (abstract) implements SocketInterface
    ├── DiscordSocket               → server info, member info WebSocket
    └── ViolationSocket implements ViolationSocketInterface

Server (abstract)
    ├── ServerSubscribe     → has violations, getDuration(), subscription active
    └── ServerNonSubscribe  → findAllViolations() readonly

Violation (abstract) implements ViolationInterface
    ├── Minor   → level field, timeout action
    ├── Medium  → level field, kick action
    └── Major   → level field, ban action
```

### 4.5 Polymorphism
**Runtime polymorphism - Violation execution:**
```java
Violation v = violationService.create(severity, userId, reason);
// v bisa Minor, Medium, atau Major
v.kickMember();      // behavior berbeda per kelas
v.banMember(duration);
v.timeoutMember(duration);
```

**Interface polymorphism - Filter pipeline:**
```java
List<FilterStrategy> filters = Arrays.asList(
    new BadwordsFilter(config.getBadwords()),
    new WhitelistFilter(config.getWhitelistRoles())
);
for (FilterStrategy filter : filters) {
    FilterResult result = filter.evaluate(message);
    if (result.isViolation()) return result;
}
```

**Controller polymorphism:**
- `ServerDashboard.mainPage()` dipanggil → `SubsDashboard` atau `NonSubsDashboard` yang respond
- `BaseServerSubsPayment.directPayment()` → behavior berbeda di Success vs Failure

### 4.6 Static Method/Member
```java
// Static factory di Violation
public static Violation create(int severity, String id, String userId, String reason)

// Static helper di ServerSubscribe
public static boolean isActive(SubsServer subscription)

// Static counter untuk tracking
private static int totalViolationCount = 0;
public static int getTotalViolationCount()
```

### 4.7 Collection Framework
```java
// ServerSubscribe — aggregated violations
private List<Violation> violations = new ArrayList<>();

// FilterService — badwords set untuk O(1) lookup
private Set<String> badwords = new HashSet<>();

// ViolationSocket — per-guild violation cache
private Map<String, List<Violation>> violationCache = new HashMap<>();

// ServerManagement — user's server list
private List<Server> servers = new ArrayList<>();
```

### 4.8 Custom Exceptions
```java
SubscriptionExpiredException extends RuntimeException
    // thrown: saat bot cek subscription dan expired

ServerNotFoundException extends RuntimeException
    // thrown: saat /servers/{id} dengan id tidak valid

UnauthorizedServerAccessException extends RuntimeException
    // thrown: saat user mencoba akses server yang bukan miliknya

FilterValidationException extends RuntimeException
    // thrown: saat input badwords/whitelist tidak valid
```

### 4.9 Class Relationships
- **Association**: `User` ↔ `Server` (owner relationship)
- **Association**: `Violation` ↔ `User` (violator reference)
- **Aggregation**: `ServerSubscribe` aggregates `List<Violation>` (violations exist independently)
- **Composition**: `Server` ↔ `FilterConfig` (config tidak exist tanpa server)
- **Dependency**: `ViolationSocket` depends on `ViolationRepo`

---

## 5. Database Schema

```sql
CREATE TABLE users (
    id          VARCHAR(20) PRIMARY KEY,
    username    VARCHAR(100) NOT NULL,
    avatar      VARCHAR(255),
    banner      VARCHAR(255),
    is_bot      BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE servers (
    id          VARCHAR(20) PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    icon        VARCHAR(255),
    owner_id    VARCHAR(20) NOT NULL,
    is_subscribed BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);

CREATE TABLE subscriptions (
    id              VARCHAR(36) PRIMARY KEY,
    server_id       VARCHAR(20) NOT NULL,
    user_id         VARCHAR(20) NOT NULL,
    start_timestamp TIMESTAMP NOT NULL,
    end_timestamp   TIMESTAMP NOT NULL,
    is_active       BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (server_id) REFERENCES servers(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE violations (
    id          VARCHAR(36) PRIMARY KEY,
    guild_id    VARCHAR(20) NOT NULL,
    user_id     VARCHAR(20) NOT NULL,
    reason      VARCHAR(500) NOT NULL,
    action      INTEGER NOT NULL,
    level       INTEGER NOT NULL,
    type        ENUM('MINOR','MEDIUM','MAJOR') NOT NULL,
    timestamp   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (guild_id) REFERENCES servers(id)
);

CREATE TABLE server_filter_config (
    id              VARCHAR(36) PRIMARY KEY,
    server_id       VARCHAR(20) UNIQUE NOT NULL,
    badwords        TEXT,
    whitelist_roles TEXT,
    whitelist_users TEXT,
    is_enabled      BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (server_id) REFERENCES servers(id)
);

CREATE TABLE auth_tokens (
    id              VARCHAR(36) PRIMARY KEY,
    user_id         VARCHAR(20) NOT NULL,
    access_token    TEXT NOT NULL,
    refresh_token   TEXT,
    expires_in      BIGINT,
    token_type      VARCHAR(50),
    scope           VARCHAR(255),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## 6. REST API Contract

### Auth (LoginAccount + ManageAccount)
```
GET  /auth/login                    → redirect Discord OAuth2
GET  /auth/callback?code=&state=    → exchange code → JWT
GET  /auth/me                       → current user (AuthUser JSON)
GET  /auth/token                    → token info (Token JSON)
POST /auth/refresh                  → refresh token
POST /auth/logout                   → invalidate session
```

### Server Management (ServerManagement hierarchy)
```
GET  /servers                           → user's Discord server list
GET  /servers/subscribed                → subscribed servers
POST /servers/subscribe                 → add subscription slot
DELETE /servers/{serverId}              → remove subscription
```

### Dashboard (ServerDashboard hierarchy)
```
GET  /servers/{serverId}/dashboard          → dashboard data (subs or non-subs)
GET  /servers/{serverId}/violations         → violation list
POST /servers/{serverId}/subscribe          → initiate subscription (mock payment)

GET  /servers/{serverId}/whitelist          → whitelist data
PUT  /servers/{serverId}/whitelist          → update whitelist
GET  /servers/{serverId}/badwords           → badwords list
PUT  /servers/{serverId}/badwords           → update badwords
GET  /servers/{serverId}/punishment         → punishment config
PUT  /servers/{serverId}/punishment         → update punishment config
GET  /servers/{serverId}/logs               → realtime logs config
```

### Payment (BaseServerSubsPayment hierarchy)
```
POST /payment/{serverId}/create             → create mock payment
GET  /payment/success?serverId=             → success callback → activate subscription
GET  /payment/failure?serverId=             → failure callback
GET  /payment/cancel?serverId=              → cancel callback
```

### Violations (REST + WebSocket)
```
GET    /violations/{guildId}                → all violations
GET    /violations/{guildId}/{id}           → single violation
POST   /violations/{guildId}                → add violation (bot only)
DELETE /violations/{guildId}/{id}           → delete violation

WebSocket /ws/connect (STOMP)
  → /app/violations/all                     → fetch all
  → /app/violations/get/{id}               → fetch one
  → /app/violations/add                     → add (UserMessage payload)
  → /app/violations/remove/{id}            → remove
  ← /topic/violations                       → broadcast updates
```

### Bot Internal API
```
POST /bot/filter/evaluate                   → evaluate message (returns FilterResult)
GET  /bot/config/{guildId}                  → get filter config
GET  /bot/subscription/{guildId}            → check subscription active/expired
POST /bot/violation/{guildId}               → report violation from bot
```

---

## 7. Implementation Phases

### Phase 1 — Backend OOP Core
- MySQL + Spring JPA entities
- Abstract classes: `Violation`, `Server`, `AccountAuthentication`
- Interfaces: `AuthenticationInterface`, `ViolationInterface`, `FilterStrategy`
- Concrete models: `Minor`, `Medium`, `Major`, `User`, `Token`, `AuthUser`, `DiscordUserResponse`
- Custom exceptions: 4 exception classes
- JPA Repositories: `ViolationRepo`, `ServerSubsRepo`
- **Rubric coverage**: Kelas&Objek, Enkapsulasi, Inheritance, Abstract/Interface, Class Relationship, Exceptions, Database

### Phase 2 — Auth & Server Management Controllers
- Discord OAuth2: `LoginAccount` + `ManageAccount` (extends `AccountAuthentication`)
- JWT Security + `SecurityConfig`
- `ServerManagement` hierarchy
- `ServerDashboard` hierarchy
- **Rubric coverage**: Polymorphism, Clean Architecture MVC, REST API

### Phase 3 — Subscription & Payment
- `ServerSubscribe` + `ServerNonSubscribe`
- `SubsServer` entity + `ServerSubsRepo`
- `BaseServerSubsPayment` → Success/Failure (mock)
- Subscription expiry checker (scheduled, static method)
- **Rubric coverage**: Inheritance, Polymorphism, Static method, Collection

### Phase 4 — WebSocket & Realtime
- `WebSocketConfig` + `WebSocketSecurityConfig`
- `BaseSocket` (abstract) + `SocketInterface`
- `DiscordSocket` + `ViolationSocket`
- **Rubric coverage**: Polymorphism, Collection Framework, Interface

### Phase 5 — Discord Bot
- Bot setup + event listeners
- `BadwordsFilter` (implements `FilterStrategy`)
- `WhitelistFilter` (implements `FilterStrategy`)
- Filter pipeline (`List<FilterStrategy>` polymorphism)
- API client to Spring Boot backend
- **Rubric coverage**: Backend APIs integration

### Phase 6 — React Frontend
- Auth flow (Discord OAuth2)
- Server list + dashboard (subs vs non-subs)
- Violation management + realtime WebSocket
- Settings: badwords, whitelist, punishment
- **Rubric coverage**: GUI/Web

### Phase 7 — Polish & Documentation
- Unit tests untuk OOP classes
- UML verification (code = diagram)
- README + video demo prep
- **Rubric coverage**: Administrasi (Class Diagram + Documentation)

---

## 8. Rubric Coverage Checklist

| Rubric Item | Points | Implementation |
|-------------|--------|----------------|
| Kelas dan Objek | 1 | 20+ classes defined |
| Enkapsulasi | 2 | All fields private with getters/setters |
| Class Relationship (Assoc/Agg/Comp) | 5 | User↔Server (assoc), ServerSubscribe↔Violations (agg), Server↔FilterConfig (comp) |
| Inheritance | 3 | 5 inheritance hierarchies |
| Abstract Class atau Interface | 2 | 7 abstract classes + 10 interfaces |
| Polymorphism | max 15 | Violation execution + Filter pipeline + Controller polymorphism |
| Static and Collection | max 10 | Violation.create() static factory + ArrayList/HashMap/HashSet |
| Custom Exceptions | max 15 | 4 custom exception classes with proper throw/catch |
| UML (Menggambar) | max 20 | SVG class diagram = code implementation |
| Clean Architecture MVC | max 10 | Controller→Service→Repository layering |
| GUI/Web | max 15 | React dashboard + dark mode SaaS UI |
| Database | ✓ | MySQL via Spring JPA |
| Backend APIs | ✓ | REST API + Discord.js bot consumer |

**Additional points opportunities:**
- Git repository (+2 jika ada team repo)
- Fitur di luar pembelajaran (Discord bot real-time moderation)
- 2 platform — web dashboard + Discord integration

---

## 9. Key Decisions

1. **React + REST** (not Thymeleaf): Controller return types changed to `ResponseEntity<T>`, hierarchy structure preserved from SVG.
2. **Mock payment**: No real payment gateway. Subscription activates after POST `/payment/create`.
3. **1 subscription tier**: Monthly only. Expiry tracked in `subscriptions.end_timestamp`.
4. **Bot features**: Badwords filter + Whitelist roles/users. Violation system (Minor/Medium/Major) is core.
5. **OOP in Java**: All filtering, business logic, and moderation decisions in Spring Boot. Discord.js only handles Discord events and forwards to backend API.
