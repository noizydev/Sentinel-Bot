# Sentinel Bot Backend — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the Java Spring Boot backend with full OOP implementation covering all PBO rubric requirements, faithful to SentinelBot.svg class diagram.

**Architecture:** Faithful SVG adaptation — abstract class + interface controller hierarchy from UML, return types adapted to `ResponseEntity<T>` for REST. JPA single-table inheritance for Violation and Server hierarchies. MySQL 8 database.

**Tech Stack:** Java 17, Spring Boot 3.2, Spring Data JPA, Spring Security 6, Spring WebSocket (STOMP), MySQL 8, jjwt 0.12.3, Lombok, JUnit 5, MockMvc.

---

## File Map

```
backend/
├── pom.xml
├── src/main/resources/
│   └── application.properties
└── src/main/java/id/gobot/sentinel/
    ├── SentinelBotApplication.java
    ├── interfaces/
    │   ├── ViolationInterface.java
    │   ├── AuthenticationInterface.java
    │   ├── ServerManagementInterface.java
    │   ├── ServerDashboardInterface.java
    │   ├── ServerSubsPaymentInterface.java
    │   ├── SocketInterface.java
    │   ├── ViolationSocketInterface.java
    │   └── FilterStrategy.java
    ├── exception/
    │   ├── SubscriptionExpiredException.java
    │   ├── ServerNotFoundException.java
    │   ├── UnauthorizedServerAccessException.java
    │   ├── FilterValidationException.java
    │   └── GlobalExceptionHandler.java
    ├── model/
    │   ├── violation/
    │   │   ├── Violation.java          (abstract @Entity)
    │   │   ├── Minor.java
    │   │   ├── Medium.java
    │   │   └── Major.java
    │   ├── server/
    │   │   ├── Server.java             (abstract @Entity)
    │   │   ├── ServerSubscribe.java
    │   │   └── ServerNonSubscribe.java
    │   ├── User.java                   (@Entity)
    │   ├── Token.java                  (DTO)
    │   ├── AuthUser.java               (session model)
    │   ├── DiscordUserResponse.java    (Discord API DTO)
    │   └── UserMessage.java            (WebSocket payload)
    ├── entity/
    │   ├── SubsServer.java
    │   ├── FilterConfig.java
    │   └── AuthToken.java
    ├── repository/
    │   ├── ViolationRepo.java
    │   ├── ServerSubsRepo.java
    │   ├── UserRepository.java
    │   ├── ServerRepository.java
    │   └── FilterConfigRepository.java
    ├── dto/
    │   ├── request/
    │   │   ├── ViolationRequest.java
    │   │   ├── BadwordsUpdateRequest.java
    │   │   └── WhitelistUpdateRequest.java
    │   └── response/
    │       ├── ApiResponse.java
    │       ├── ViolationResponse.java
    │       ├── ServerResponse.java
    │       └── SubscriptionResponse.java
    ├── config/
    │   ├── SecurityConfig.java
    │   ├── WebConfig.java
    │   ├── WebSocketConfig.java
    │   ├── WebSocketSecurityConfig.java
    │   └── JwtUtil.java
    ├── service/
    │   ├── DiscordApiService.java
    │   ├── UserService.java
    │   ├── ViolationService.java
    │   ├── SubscriptionService.java
    │   └── FilterService.java
    ├── controller/
    │   ├── auth/
    │   │   ├── AccountAuthentication.java   (abstract)
    │   │   ├── LoginAccount.java
    │   │   └── ManageAccount.java
    │   ├── server/
    │   │   ├── ServerManagement.java        (abstract)
    │   │   ├── ServerNonSubsDashboard.java
    │   │   └── ServerSubsDashboard.java
    │   └── dashboard/
    │       ├── ServerDashboard.java         (abstract)
    │       ├── SubsDashboard.java
    │       └── NonSubsDashboard.java
    ├── payment/
    │   ├── BaseServerSubsPayment.java       (abstract)
    │   ├── SuccessfullServerSubsPayment.java
    │   └── FailureServerSubsPayment.java
    └── socket/
        ├── BaseSocket.java                  (abstract)
        ├── DiscordSocket.java
        └── ViolationSocket.java

src/test/java/id/gobot/sentinel/
├── model/ViolationHierarchyTest.java
├── model/ServerHierarchyTest.java
├── service/ViolationServiceTest.java
├── service/SubscriptionServiceTest.java
└── controller/AuthControllerTest.java
```

---

## Task 1: Spring Boot Project Initialization

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/resources/application.properties`
- Create: `backend/src/main/java/id/gobot/sentinel/SentinelBotApplication.java`

- [ ] **Step 1: Create backend directory and pom.xml**

```xml
<!-- backend/pom.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>
    <groupId>id.gobot</groupId>
    <artifactId>sentinel-bot</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>sentinel-bot</name>
    <description>Sentinel Bot - Discord Security SaaS</description>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-websocket</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.3</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create application.properties**

```properties
# backend/src/main/resources/application.properties
spring.application.name=sentinel-bot
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/sentinel_bot?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:password}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true

# Discord OAuth2
discord.client.id=${DISCORD_CLIENT_ID:your-client-id}
discord.client.secret=${DISCORD_CLIENT_SECRET:your-client-secret}
discord.callback.url=${DISCORD_CALLBACK_URL:http://localhost:8080/auth/callback}
discord.base.url=https://discord.com/api/v10

# JWT
jwt.secret=${JWT_SECRET:sentinel-bot-secret-key-min-32-chars-long}
jwt.expiration.ms=86400000

# CORS
cors.allowed.origins=${CORS_ORIGINS:http://localhost:3000}

# Bot internal API key
bot.api.key=${BOT_API_KEY:sentinel-bot-internal-key}
```

- [ ] **Step 3: Create main application class**

```java
// backend/src/main/java/id/gobot/sentinel/SentinelBotApplication.java
package id.gobot.sentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SentinelBotApplication {
    public static void main(String[] args) {
        SpringApplication.run(SentinelBotApplication.class, args);
    }
}
```

- [ ] **Step 4: Verify project builds**

```bash
cd backend
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 5: Commit**

```bash
git add backend/
git commit -m "feat: initialize Spring Boot backend project"
```

---

## Task 2: Define All Interfaces

**Files:**
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/ViolationInterface.java`
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/AuthenticationInterface.java`
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/ServerManagementInterface.java`
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/ServerDashboardInterface.java`
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/ServerSubsPaymentInterface.java`
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/SocketInterface.java`
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/ViolationSocketInterface.java`
- Create: `backend/src/main/java/id/gobot/sentinel/interfaces/FilterStrategy.java`

- [ ] **Step 1: Create ViolationInterface**

```java
// interfaces/ViolationInterface.java
package id.gobot.sentinel.interfaces;

public interface ViolationInterface {
    void kickMember();
    void banMember(int duration);
    void timeoutMember(int duration);
}
```

- [ ] **Step 2: Create AuthenticationInterface**

```java
// interfaces/AuthenticationInterface.java
package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;

public interface AuthenticationInterface {
    ResponseEntity<?> login(String redirectUri);
    ResponseEntity<?> callback(String code);
}
```

- [ ] **Step 3: Create ServerManagementInterface**

```java
// interfaces/ServerManagementInterface.java
package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;

public interface ServerManagementInterface {
    String path = "/servers";
    ResponseEntity<?> directAuth();
}
```

- [ ] **Step 4: Create ServerDashboardInterface**

```java
// interfaces/ServerDashboardInterface.java
package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;

public interface ServerDashboardInterface {
    ResponseEntity<?> directAuth();
    ResponseEntity<?> directAuth(String serverId);
    ResponseEntity<?> directPayment(String serverId);
    ResponseEntity<?> directServerList();
}
```

- [ ] **Step 5: Create ServerSubsPaymentInterface**

```java
// interfaces/ServerSubsPaymentInterface.java
package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;

public interface ServerSubsPaymentInterface {
    ResponseEntity<?> directAuth();
    ResponseEntity<?> directAuth(String serverId);
    SimpMessagingTemplate getMessageTemplate();
}
```

- [ ] **Step 6: Create SocketInterface**

```java
// interfaces/SocketInterface.java
package id.gobot.sentinel.interfaces;

import org.springframework.messaging.simp.SimpMessagingTemplate;

public interface SocketInterface {
    String path = "/ws";
    SimpMessagingTemplate getMessageTemplate();
}
```

- [ ] **Step 7: Create ViolationSocketInterface**

```java
// interfaces/ViolationSocketInterface.java
package id.gobot.sentinel.interfaces;

public interface ViolationSocketInterface {
    void handleAllViolations(Integer page);
    void handleViolation(String id);
}
```

- [ ] **Step 8: Create FilterStrategy**

```java
// interfaces/FilterStrategy.java
package id.gobot.sentinel.interfaces;

public interface FilterStrategy {
    FilterResult evaluate(String content, String userId, String guildId);

    record FilterResult(boolean isViolation, int severity, String reason) {
        public static FilterResult pass() {
            return new FilterResult(false, 0, null);
        }
        public static FilterResult violation(int severity, String reason) {
            return new FilterResult(true, severity, reason);
        }
    }
}
```

- [ ] **Step 9: Compile to verify interfaces**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 10: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/interfaces/
git commit -m "feat: add all OOP interfaces (ViolationInterface, AuthenticationInterface, etc.)"
```

---

## Task 3: Custom Exceptions

**Files:**
- Create: `exception/SubscriptionExpiredException.java`
- Create: `exception/ServerNotFoundException.java`
- Create: `exception/UnauthorizedServerAccessException.java`
- Create: `exception/FilterValidationException.java`
- Create: `exception/GlobalExceptionHandler.java`

- [ ] **Step 1: Write failing test**

```java
// src/test/java/id/gobot/sentinel/exception/ExceptionTest.java
package id.gobot.sentinel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionTest {

    @Test
    void subscriptionExpiredExceptionCarriesMessage() {
        var ex = new SubscriptionExpiredException("server-123");
        assertTrue(ex.getMessage().contains("server-123"));
        assertInstanceOf(RuntimeException.class, ex);
    }

    @Test
    void serverNotFoundExceptionCarriesServerId() {
        var ex = new ServerNotFoundException("guild-456");
        assertTrue(ex.getMessage().contains("guild-456"));
    }

    @Test
    void unauthorizedAccessExceptionHasMessage() {
        var ex = new UnauthorizedServerAccessException("user-1", "server-2");
        assertTrue(ex.getMessage().contains("user-1"));
    }

    @Test
    void filterValidationExceptionHasMessage() {
        var ex = new FilterValidationException("bad input");
        assertTrue(ex.getMessage().contains("bad input"));
    }
}
```

- [ ] **Step 2: Run test — expect compile failure**

```bash
./mvnw test -Dtest=ExceptionTest -q 2>&1 | tail -5
```

Expected: `COMPILATION ERROR` (classes don't exist yet)

- [ ] **Step 3: Create exception classes**

```java
// exception/SubscriptionExpiredException.java
package id.gobot.sentinel.exception;

public class SubscriptionExpiredException extends RuntimeException {
    public SubscriptionExpiredException(String serverId) {
        super("Subscription expired for server: " + serverId);
    }
}
```

```java
// exception/ServerNotFoundException.java
package id.gobot.sentinel.exception;

public class ServerNotFoundException extends RuntimeException {
    public ServerNotFoundException(String serverId) {
        super("Server not found: " + serverId);
    }
}
```

```java
// exception/UnauthorizedServerAccessException.java
package id.gobot.sentinel.exception;

public class UnauthorizedServerAccessException extends RuntimeException {
    public UnauthorizedServerAccessException(String userId, String serverId) {
        super("User " + userId + " is not authorized to access server: " + serverId);
    }
}
```

```java
// exception/FilterValidationException.java
package id.gobot.sentinel.exception;

public class FilterValidationException extends RuntimeException {
    public FilterValidationException(String message) {
        super("Filter validation failed: " + message);
    }
}
```

- [ ] **Step 4: Create GlobalExceptionHandler**

```java
// exception/GlobalExceptionHandler.java
package id.gobot.sentinel.exception;

import id.gobot.sentinel.dto.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SubscriptionExpiredException.class)
    public ResponseEntity<ApiResponse<Void>> handleSubscriptionExpired(SubscriptionExpiredException ex) {
        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(ServerNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleServerNotFound(ServerNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(UnauthorizedServerAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(UnauthorizedServerAccessException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(FilterValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleFilterValidation(FilterValidationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Internal server error: " + ex.getMessage()));
    }
}
```

Note: `ApiResponse` will be created in Task 8. For now, create a stub:

```java
// dto/response/ApiResponse.java  (stub — will be completed in Task 8)
package id.gobot.sentinel.dto.response;

public record ApiResponse<T>(boolean success, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "Success", data);
    }
    public static ApiResponse<Void> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
```

- [ ] **Step 5: Run tests — expect pass**

```bash
./mvnw test -Dtest=ExceptionTest -q
```

Expected: `Tests run: 4, Failures: 0, Errors: 0`

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/exception/ \
        backend/src/main/java/id/gobot/sentinel/dto/ \
        backend/src/test/java/id/gobot/sentinel/exception/
git commit -m "feat: add custom exceptions and GlobalExceptionHandler"
```

---

## Task 4: Violation Model Hierarchy (Core OOP Demo)

**Files:**
- Create: `model/violation/Violation.java` (abstract @Entity)
- Create: `model/violation/Minor.java`
- Create: `model/violation/Medium.java`
- Create: `model/violation/Major.java`
- Test: `src/test/java/id/gobot/sentinel/model/ViolationHierarchyTest.java`

- [ ] **Step 1: Write failing tests**

```java
// src/test/java/id/gobot/sentinel/model/ViolationHierarchyTest.java
package id.gobot.sentinel.model;

import id.gobot.sentinel.model.violation.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ViolationHierarchyTest {

    @BeforeEach
    void resetCounter() {
        // Reset static counter between tests via reflection if needed
    }

    @Test
    void minorViolationHasLevelAndTimesOut() {
        Minor minor = new Minor("v1", "user1", "spamming", 1);
        assertEquals("v1", minor.getId());
        assertEquals("user1", minor.getUserId());
        assertEquals(1, minor.getLevel());
        assertEquals(1, minor.getAction()); // action 1 = timeout
    }

    @Test
    void mediumViolationHasLevelAndKicks() {
        Medium medium = new Medium("v2", "user1", "harassment", 2);
        assertEquals(2, medium.getLevel());
        assertEquals(2, medium.getAction()); // action 2 = kick
    }

    @Test
    void majorViolationHasLevelAndBans() {
        Major major = new Major("v3", "user1", "raiding", 3);
        assertEquals(3, major.getLevel());
        assertEquals(3, major.getAction()); // action 3 = ban
    }

    @Test
    void staticFactoryCreatesCorrectSubtype() {
        Violation v1 = Violation.create(1, "u1", "reason");
        Violation v2 = Violation.create(2, "u1", "reason");
        Violation v3 = Violation.create(3, "u1", "reason");
        assertInstanceOf(Minor.class, v1);
        assertInstanceOf(Medium.class, v2);
        assertInstanceOf(Major.class, v3);
    }

    @Test
    void polymorphismExecutesDifferentActions() {
        List<Violation> violations = Arrays.asList(
            new Minor("v1", "u1", "reason", 1),
            new Medium("v2", "u1", "reason", 2),
            new Major("v3", "u1", "reason", 3)
        );
        int[] expectedActions = {1, 2, 3};
        for (int i = 0; i < violations.size(); i++) {
            assertEquals(expectedActions[i], violations.get(i).getAction());
        }
    }

    @Test
    void staticCounterTracksCreatedViolations() {
        int before = Violation.getTotalViolationCount();
        new Minor("vx", "u1", "r", 1);
        assertEquals(before + 1, Violation.getTotalViolationCount());
    }

    @Test
    void invalidSeverityThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> Violation.create(99, "u1", "reason"));
    }

    @Test
    void violationTimestampIsSetOnCreation() {
        Minor minor = new Minor("v1", "u1", "reason", 1);
        assertNotNull(minor.getTimestamp());
    }
}
```

- [ ] **Step 2: Run test — expect compile failure**

```bash
./mvnw test -Dtest=ViolationHierarchyTest -q 2>&1 | tail -5
```

Expected: `COMPILATION ERROR`

- [ ] **Step 3: Create abstract Violation entity**

```java
// model/violation/Violation.java
package id.gobot.sentinel.model.violation;

import id.gobot.sentinel.interfaces.ViolationInterface;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "violations")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Violation implements ViolationInterface {

    @Id
    private String id;

    @Column(name = "guild_id")
    private String guildId;

    @Column(name = "user_id")
    private String userId;

    private String reason;

    private int action;

    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp;

    private static int totalViolationCount = 0;

    protected Violation(String id, String userId, String reason) {
        this.id = (id != null) ? id : UUID.randomUUID().toString();
        this.userId = userId;
        this.reason = reason;
        this.timestamp = new Date();
        totalViolationCount++;
    }

    public static int getTotalViolationCount() {
        return totalViolationCount;
    }

    public static Violation create(int severity, String userId, String reason) {
        String id = UUID.randomUUID().toString();
        return switch (severity) {
            case 1 -> new Minor(id, userId, reason, 1);
            case 2 -> new Medium(id, userId, reason, 2);
            case 3 -> new Major(id, userId, reason, 3);
            default -> throw new IllegalArgumentException("Invalid severity level: " + severity);
        };
    }

    @Override
    public void kickMember() {
        this.action = 2;
    }

    @Override
    public void banMember(int duration) {
        this.action = 3;
    }

    @Override
    public void timeoutMember(int duration) {
        this.action = 1;
    }
}
```

- [ ] **Step 4: Create Minor, Medium, Major**

```java
// model/violation/Minor.java
package id.gobot.sentinel.model.violation;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MINOR")
@Getter
@Setter
@NoArgsConstructor
public class Minor extends Violation {

    private int level;

    public Minor(String id, String userId, String reason, int level) {
        super(id, userId, reason);
        this.level = level;
        timeoutMember(10);
    }

    @Override
    public void timeoutMember(int duration) {
        super.timeoutMember(duration);
    }
}
```

```java
// model/violation/Medium.java
package id.gobot.sentinel.model.violation;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MEDIUM")
@Getter
@Setter
@NoArgsConstructor
public class Medium extends Violation {

    private int level;

    public Medium(String id, String userId, String reason, int level) {
        super(id, userId, reason);
        this.level = level;
        kickMember();
    }

    @Override
    public void kickMember() {
        super.kickMember();
    }
}
```

```java
// model/violation/Major.java
package id.gobot.sentinel.model.violation;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MAJOR")
@Getter
@Setter
@NoArgsConstructor
public class Major extends Violation {

    private int level;

    public Major(String id, String userId, String reason, int level) {
        super(id, userId, reason);
        this.level = level;
        banMember(0);
    }

    @Override
    public void banMember(int duration) {
        super.banMember(duration);
    }
}
```

- [ ] **Step 5: Run tests — expect all pass**

```bash
./mvnw test -Dtest=ViolationHierarchyTest -q
```

Expected: `Tests run: 8, Failures: 0, Errors: 0`

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/model/violation/ \
        backend/src/test/java/id/gobot/sentinel/model/ViolationHierarchyTest.java
git commit -m "feat: add Violation abstract class hierarchy (Minor, Medium, Major) with polymorphism"
```

---

## Task 5: Server Model Hierarchy

**Files:**
- Create: `model/server/Server.java` (abstract @Entity)
- Create: `model/server/ServerSubscribe.java`
- Create: `model/server/ServerNonSubscribe.java`
- Test: `src/test/java/id/gobot/sentinel/model/ServerHierarchyTest.java`

- [ ] **Step 1: Write failing tests**

```java
// src/test/java/id/gobot/sentinel/model/ServerHierarchyTest.java
package id.gobot.sentinel.model;

import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.model.server.ServerSubscribe;
import id.gobot.sentinel.model.server.ServerNonSubscribe;
import id.gobot.sentinel.model.violation.Minor;
import id.gobot.sentinel.model.violation.Violation;
import org.junit.jupiter.api.Test;
import java.util.Date;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ServerHierarchyTest {

    @Test
    void serverSubscribeAggregatesViolations() {
        ServerSubscribe server = new ServerSubscribe("guild-1", "Test Server");
        Violation v = new Minor("v1", "u1", "spam", 1);
        server.addViolation(v);
        assertEquals(1, server.getViolations().size());
    }

    @Test
    void serverSubscribeRemovesViolationById() {
        ServerSubscribe server = new ServerSubscribe("guild-1", "Test Server");
        server.addViolation(new Minor("v1", "u1", "spam", 1));
        server.addViolation(new Minor("v2", "u2", "flood", 1));
        server.removeViolation("v1");
        assertEquals(1, server.getViolations().size());
        assertEquals("v2", server.getViolations().get(0).getId());
    }

    @Test
    void serverSubscribeGetDurationReturnsDiff() {
        ServerSubscribe server = new ServerSubscribe("guild-1", "Test Server");
        Date start = new Date(0);
        Date end = new Date(86400000L); // 1 day in ms
        server.setSubscriptionStartAt(start);
        server.setSubscriptionEndTime(end);
        assertEquals(86400000L, server.getDuration());
    }

    @Test
    void isActiveReturnsTrueWhenNotExpired() {
        SubsServer sub = new SubsServer();
        sub.setEndTimestamp(new Date(System.currentTimeMillis() + 86400000L));
        assertTrue(ServerSubscribe.isActive(sub));
    }

    @Test
    void isActiveReturnsFalseWhenExpired() {
        SubsServer sub = new SubsServer();
        sub.setEndTimestamp(new Date(System.currentTimeMillis() - 1000));
        assertFalse(ServerSubscribe.isActive(sub));
    }

    @Test
    void serverNonSubscribeFindAllViolationsReturnsEmpty() {
        ServerNonSubscribe server = new ServerNonSubscribe("guild-2", "Other Server");
        List<Violation> violations = server.findAllViolations();
        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }
}
```

- [ ] **Step 2: Run test — expect compile failure**

```bash
./mvnw test -Dtest=ServerHierarchyTest -q 2>&1 | tail -5
```

- [ ] **Step 3: Create SubsServer entity stub (needed for test compilation)**

```java
// entity/SubsServer.java
package id.gobot.sentinel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.Date;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
public class SubsServer {

    @Id
    private String id;

    @Column(name = "server_id")
    private String serverId;

    @Column(name = "user_id")
    private String userId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "start_timestamp")
    private Date startTimestamp;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "end_timestamp")
    private Date endTimestamp;

    @Column(name = "is_active")
    private boolean active = true;

    public SubsServer(String id, String serverId, String userId, Date start, Date end) {
        this.id = id;
        this.serverId = serverId;
        this.userId = userId;
        this.startTimestamp = start;
        this.endTimestamp = end;
        this.active = true;
    }
}
```

- [ ] **Step 4: Create abstract Server entity**

```java
// model/server/Server.java
package id.gobot.sentinel.model.server;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "servers")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "server_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Server {

    @Id
    private String id;

    private String icon;
    private String name;

    @Column(name = "owner_id")
    private String ownerId;

    protected Server(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getIconURL() {
        return (icon != null)
            ? "https://cdn.discordapp.com/icons/" + id + "/" + icon + ".png"
            : null;
    }
}
```

- [ ] **Step 5: Create ServerSubscribe and ServerNonSubscribe**

```java
// model/server/ServerSubscribe.java
package id.gobot.sentinel.model.server;

import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.model.violation.Violation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@DiscriminatorValue("SUBSCRIBED")
@Getter
@Setter
@NoArgsConstructor
public class ServerSubscribe extends Server {

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "subscription_start_at")
    private Date subscriptionStartAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "subscription_end_time")
    private Date subscriptionEndTime;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "guild_id")
    private List<Violation> violations = new ArrayList<>();

    public ServerSubscribe(String id, String name) {
        super(id, name);
    }

    public long getDuration() {
        if (subscriptionStartAt == null || subscriptionEndTime == null) return 0L;
        return subscriptionEndTime.getTime() - subscriptionStartAt.getTime();
    }

    public void addViolation(Violation v) {
        violations.add(v);
    }

    public void removeViolation(String id) {
        violations.removeIf(v -> v.getId().equals(id));
    }

    public static boolean isActive(SubsServer sub) {
        return sub != null
            && sub.getEndTimestamp() != null
            && sub.getEndTimestamp().after(new Date());
    }
}
```

```java
// model/server/ServerNonSubscribe.java
package id.gobot.sentinel.model.server;

import id.gobot.sentinel.model.violation.Violation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("NON_SUBSCRIBED")
@Getter
@Setter
@NoArgsConstructor
public class ServerNonSubscribe extends Server {

    public ServerNonSubscribe(String id, String name) {
        super(id, name);
    }

    public List<Violation> findAllViolations() {
        return new ArrayList<>();
    }
}
```

- [ ] **Step 6: Run tests — expect all pass**

```bash
./mvnw test -Dtest=ServerHierarchyTest -q
```

Expected: `Tests run: 6, Failures: 0, Errors: 0`

- [ ] **Step 7: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/model/server/ \
        backend/src/main/java/id/gobot/sentinel/entity/SubsServer.java \
        backend/src/test/java/id/gobot/sentinel/model/ServerHierarchyTest.java
git commit -m "feat: add Server abstract class hierarchy (ServerSubscribe, ServerNonSubscribe)"
```

---

## Task 6: Auth and Discord Models

**Files:**
- Create: `model/User.java` (@Entity)
- Create: `model/Token.java` (DTO)
- Create: `model/AuthUser.java`
- Create: `model/DiscordUserResponse.java`
- Create: `model/UserMessage.java`

- [ ] **Step 1: Create User entity**

```java
// model/User.java
package id.gobot.sentinel.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    private String id;

    private String username;
    private String icon;
    private String banner;

    @Column(name = "is_bot")
    private boolean bot = false;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt = new Date();

    public User(String id) {
        this.id = id;
    }

    public String getAvatarURL() {
        return (icon != null)
            ? "https://cdn.discordapp.com/avatars/" + id + "/" + icon + ".png"
            : "https://cdn.discordapp.com/embed/avatars/0.png";
    }

    public String getBannerURL() {
        return (banner != null)
            ? "https://cdn.discordapp.com/banners/" + id + "/" + banner + ".png"
            : null;
    }
}
```

- [ ] **Step 2: Create Token DTO**

```java
// model/Token.java
package id.gobot.sentinel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Token {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("expires_in")
    private Long expiresIn;

    @JsonProperty("refresh_token")
    private String refreshToken;

    private String scope;
}
```

- [ ] **Step 3: Create DiscordUserResponse**

```java
// model/DiscordUserResponse.java
package id.gobot.sentinel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiscordUserResponse {

    private String id;
    private String username;
    private String avatar;

    @JsonProperty("global_name")
    private String globalName;

    @JsonProperty("public_flags")
    private Long publicFlags;

    public String getAvatarURL() {
        return (avatar != null)
            ? "https://cdn.discordapp.com/avatars/" + id + "/" + avatar + ".png"
            : "https://cdn.discordapp.com/embed/avatars/0.png";
    }
}
```

- [ ] **Step 4: Create AuthUser**

```java
// model/AuthUser.java
package id.gobot.sentinel.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthUser {

    private String[] scopes;
    private String expires;
    private DiscordUserResponse user;
}
```

- [ ] **Step 5: Create UserMessage (WebSocket payload)**

```java
// model/UserMessage.java
package id.gobot.sentinel.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserMessage {

    private String id;
    private String userId;
    private String content;
}
```

- [ ] **Step 6: Create remaining entities (FilterConfig, AuthToken)**

```java
// entity/FilterConfig.java
package id.gobot.sentinel.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "server_filter_config")
@Getter
@Setter
@NoArgsConstructor
public class FilterConfig {

    @Id
    private String id;

    @Column(name = "server_id", unique = true)
    private String serverId;

    @Column(columnDefinition = "TEXT")
    private String badwords;

    @Column(name = "whitelist_roles", columnDefinition = "TEXT")
    private String whitelistRoles;

    @Column(name = "whitelist_users", columnDefinition = "TEXT")
    private String whitelistUsers;

    @Column(name = "is_enabled")
    private boolean enabled = true;

    public FilterConfig(String serverId) {
        this.id = java.util.UUID.randomUUID().toString();
        this.serverId = serverId;
        this.badwords = "[]";
        this.whitelistRoles = "[]";
        this.whitelistUsers = "[]";
    }
}
```

```java
// entity/AuthToken.java
package id.gobot.sentinel.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "auth_tokens")
@Getter
@Setter
@NoArgsConstructor
public class AuthToken {

    @Id
    private String id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken;

    @Column(name = "expires_in")
    private Long expiresIn;

    @Column(name = "token_type")
    private String tokenType;

    private String scope;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt = new Date();

    public AuthToken(String userId, String accessToken, String refreshToken,
                     Long expiresIn, String tokenType, String scope) {
        this.id = java.util.UUID.randomUUID().toString();
        this.userId = userId;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.tokenType = tokenType;
        this.scope = scope;
    }
}
```

- [ ] **Step 7: Compile all**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 8: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/model/ \
        backend/src/main/java/id/gobot/sentinel/entity/
git commit -m "feat: add User, Token, AuthUser, DiscordUserResponse, UserMessage models and entities"
```

---

## Task 7: JPA Repositories

**Files:**
- Create: `repository/ViolationRepo.java`
- Create: `repository/ServerSubsRepo.java`
- Create: `repository/UserRepository.java`
- Create: `repository/ServerRepository.java`
- Create: `repository/FilterConfigRepository.java`

- [ ] **Step 1: Create all repositories**

```java
// repository/ViolationRepo.java
package id.gobot.sentinel.repository;

import id.gobot.sentinel.model.violation.Violation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ViolationRepo extends JpaRepository<Violation, String> {
    Optional<Violation> findByIdAndGuildId(String id, String guildId);
    List<Violation> findAllByGuildId(String guildId);
    List<Violation> findAllByUserId(String userId);
    void deleteByIdAndGuildId(String id, String guildId);
}
```

```java
// repository/ServerSubsRepo.java
package id.gobot.sentinel.repository;

import id.gobot.sentinel.entity.SubsServer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServerSubsRepo extends JpaRepository<SubsServer, String> {
    Optional<SubsServer> findSubsServerByServerId(String serverId);
    List<SubsServer> findAllByUserId(String userId);
    List<SubsServer> findAllByActiveTrue();
}
```

```java
// repository/UserRepository.java
package id.gobot.sentinel.repository;

import id.gobot.sentinel.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
}
```

```java
// repository/ServerRepository.java
package id.gobot.sentinel.repository;

import id.gobot.sentinel.model.server.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServerRepository extends JpaRepository<Server, String> {
    List<Server> findAllByOwnerId(String ownerId);
}
```

```java
// repository/FilterConfigRepository.java
package id.gobot.sentinel.repository;

import id.gobot.sentinel.entity.FilterConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface FilterConfigRepository extends JpaRepository<FilterConfig, String> {
    Optional<FilterConfig> findByServerId(String serverId);
}
```

- [ ] **Step 2: Create remaining DTOs**

```java
// dto/response/ServerResponse.java
package id.gobot.sentinel.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServerResponse {
    private String id;
    private String name;
    private String iconURL;
    private boolean subscribed;
    private String ownerId;
}
```

```java
// dto/response/ViolationResponse.java
package id.gobot.sentinel.dto.response;

import lombok.*;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ViolationResponse {
    private String id;
    private String guildId;
    private String userId;
    private String reason;
    private int action;
    private String type;
    private Date timestamp;
}
```

```java
// dto/response/SubscriptionResponse.java
package id.gobot.sentinel.dto.response;

import lombok.*;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {
    private String id;
    private String serverId;
    private Date startTimestamp;
    private Date endTimestamp;
    private boolean active;
}
```

```java
// dto/request/ViolationRequest.java
package id.gobot.sentinel.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ViolationRequest {
    private String userId;
    private String reason;
    private int severity; // 1=Minor, 2=Medium, 3=Major
}
```

```java
// dto/request/BadwordsUpdateRequest.java
package id.gobot.sentinel.dto.request;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BadwordsUpdateRequest {
    private List<String> badwords;
}
```

```java
// dto/request/WhitelistUpdateRequest.java
package id.gobot.sentinel.dto.request;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WhitelistUpdateRequest {
    private List<String> roleIds;
    private List<String> userIds;
}
```

- [ ] **Step 3: Compile all**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/repository/ \
        backend/src/main/java/id/gobot/sentinel/dto/
git commit -m "feat: add JPA repositories (ViolationRepo, ServerSubsRepo) and DTOs"
```

---

## Task 8: JWT Utility and Security Config

**Files:**
- Create: `config/JwtUtil.java`
- Create: `config/SecurityConfig.java`
- Create: `config/WebConfig.java`

- [ ] **Step 1: Create JwtUtil**

```java
// config/JwtUtil.java
package id.gobot.sentinel.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration.ms}")
    private long expirationMs;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String userId) {
        return Jwts.builder()
                .subject(userId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getKey())
                .compact();
    }

    public String extractUserId(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isValid(String token) {
        try {
            extractUserId(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

- [ ] **Step 2: Create JwtAuthFilter**

```java
// config/JwtAuthFilter.java
package id.gobot.sentinel.config;

import id.gobot.sentinel.model.User;
import id.gobot.sentinel.repository.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtUtil.isValid(token)) {
                String userId = jwtUtil.extractUserId(token);
                Optional<User> user = userRepository.findById(userId);
                if (user.isPresent()) {
                    List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
                    UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(userId, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
```

- [ ] **Step 3: Create SecurityConfig**

```java
// config/SecurityConfig.java
package id.gobot.sentinel.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/login", "/auth/callback").permitAll()
                .requestMatchers("/bot/**").permitAll()  // bot uses API key, not JWT
                .requestMatchers("/ws/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

- [ ] **Step 4: Create WebConfig (CORS)**

```java
// config/WebConfig.java
package id.gobot.sentinel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${cors.allowed.origins}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins.split(","))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

- [ ] **Step 5: Compile**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/config/
git commit -m "feat: add JWT utility, security filter chain, and CORS config"
```

---

## Task 9: Services

**Files:**
- Create: `service/DiscordApiService.java`
- Create: `service/UserService.java`
- Create: `service/ViolationService.java`
- Create: `service/SubscriptionService.java`
- Create: `service/FilterService.java`
- Test: `src/test/java/id/gobot/sentinel/service/ViolationServiceTest.java`

- [ ] **Step 1: Write failing test for ViolationService**

```java
// src/test/java/id/gobot/sentinel/service/ViolationServiceTest.java
package id.gobot.sentinel.service;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.exception.ServerNotFoundException;
import id.gobot.sentinel.model.violation.*;
import id.gobot.sentinel.repository.ViolationRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViolationServiceTest {

    @Mock
    private ViolationRepo violationRepo;

    @InjectMocks
    private ViolationService violationService;

    @Test
    void addViolationCreatesMinorForSeverity1() {
        var req = new ViolationRequest("user1", "spam", 1);
        when(violationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Violation result = violationService.addViolation("guild-1", req);

        assertInstanceOf(Minor.class, result);
        assertEquals("guild-1", result.getGuildId());
        verify(violationRepo).save(result);
    }

    @Test
    void addViolationCreatesMajorForSeverity3() {
        var req = new ViolationRequest("user1", "raid", 3);
        when(violationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Violation result = violationService.addViolation("guild-1", req);

        assertInstanceOf(Major.class, result);
    }

    @Test
    void getAllViolationsDelegatesToRepo() {
        when(violationRepo.findAllByGuildId("guild-1")).thenReturn(List.of());
        List<Violation> result = violationService.getAllViolations("guild-1");
        assertTrue(result.isEmpty());
        verify(violationRepo).findAllByGuildId("guild-1");
    }

    @Test
    void removeViolationThrowsIfNotFound() {
        when(violationRepo.findByIdAndGuildId("v1", "guild-1")).thenReturn(Optional.empty());
        assertThrows(ServerNotFoundException.class,
            () -> violationService.removeViolation("guild-1", "v1"));
    }
}
```

- [ ] **Step 2: Run test — expect compile failure**

```bash
./mvnw test -Dtest=ViolationServiceTest -q 2>&1 | tail -5
```

- [ ] **Step 3: Create DiscordApiService**

```java
// service/DiscordApiService.java
package id.gobot.sentinel.service;

import id.gobot.sentinel.model.DiscordUserResponse;
import id.gobot.sentinel.model.Token;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class DiscordApiService {

    @Value("${discord.client.id}")
    private String clientId;

    @Value("${discord.client.secret}")
    private String clientSecret;

    @Value("${discord.callback.url}")
    private String callbackUrl;

    @Value("${discord.base.url}")
    private String discordBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Token exchangeCode(String code) {
        String url = "https://discord.com/api/oauth2/token";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("grant_type", "authorization_code");
        body.add("code", code);
        body.add("redirect_uri", callbackUrl);
        HttpEntity<MultiValueMap<String, String>> req = new HttpEntity<>(body, headers);
        ResponseEntity<Token> resp = restTemplate.postForEntity(url, req, Token.class);
        return Objects.requireNonNull(resp.getBody());
    }

    public DiscordUserResponse getCurrentUser(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<Void> req = new HttpEntity<>(headers);
        ResponseEntity<DiscordUserResponse> resp = restTemplate.exchange(
            discordBaseUrl + "/users/@me", HttpMethod.GET, req, DiscordUserResponse.class);
        return Objects.requireNonNull(resp.getBody());
    }

    public Token refreshToken(String refreshToken) {
        String url = "https://discord.com/api/oauth2/token";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("grant_type", "refresh_token");
        body.add("refresh_token", refreshToken);
        HttpEntity<MultiValueMap<String, String>> req = new HttpEntity<>(body, headers);
        ResponseEntity<Token> resp = restTemplate.postForEntity(url, req, Token.class);
        return Objects.requireNonNull(resp.getBody());
    }

    public String buildAuthUrl() {
        return "https://discord.com/api/oauth2/authorize?client_id=" + clientId
            + "&redirect_uri=" + callbackUrl
            + "&response_type=code&scope=identify%20guilds";
    }
}
```

- [ ] **Step 4: Create UserService**

```java
// service/UserService.java
package id.gobot.sentinel.service;

import id.gobot.sentinel.model.DiscordUserResponse;
import id.gobot.sentinel.model.User;
import id.gobot.sentinel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User saveOrUpdate(DiscordUserResponse discordUser) {
        User user = userRepository.findById(discordUser.getId())
            .orElse(new User(discordUser.getId()));
        user.setUsername(discordUser.getUsername());
        user.setIcon(discordUser.getAvatar());
        return userRepository.save(user);
    }

    public User getById(String userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    }
}
```

- [ ] **Step 5: Create ViolationService**

```java
// service/ViolationService.java
package id.gobot.sentinel.service;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.exception.ServerNotFoundException;
import id.gobot.sentinel.model.violation.Violation;
import id.gobot.sentinel.repository.ViolationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class ViolationService {

    @Autowired
    private ViolationRepo violationRepo;

    private final Map<String, List<Violation>> violationCache = new HashMap<>();

    public Violation addViolation(String guildId, ViolationRequest request) {
        Violation violation = Violation.create(request.getSeverity(),
            request.getUserId(), request.getReason());
        violation.setGuildId(guildId);
        Violation saved = violationRepo.save(violation);
        violationCache.remove(guildId);
        return saved;
    }

    public List<Violation> getAllViolations(String guildId) {
        return violationCache.computeIfAbsent(guildId,
            id -> violationRepo.findAllByGuildId(id));
    }

    public Violation getViolationById(String guildId, String id) {
        return violationRepo.findByIdAndGuildId(id, guildId)
            .orElseThrow(() -> new ServerNotFoundException(id));
    }

    public void removeViolation(String guildId, String id) {
        violationRepo.findByIdAndGuildId(id, guildId)
            .orElseThrow(() -> new ServerNotFoundException(id));
        violationRepo.deleteByIdAndGuildId(id, guildId);
        violationCache.remove(guildId);
    }
}
```

- [ ] **Step 6: Create SubscriptionService**

```java
// service/SubscriptionService.java
package id.gobot.sentinel.service;

import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.exception.SubscriptionExpiredException;
import id.gobot.sentinel.model.server.ServerSubscribe;
import id.gobot.sentinel.repository.ServerSubsRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class SubscriptionService {

    @Autowired
    private ServerSubsRepo serverSubsRepo;

    public SubsServer createSubscription(String serverId, String userId) {
        Date now = new Date();
        Date end = new Date(now.getTime() + 30L * 24 * 60 * 60 * 1000); // 30 days
        SubsServer sub = new SubsServer(UUID.randomUUID().toString(), serverId, userId, now, end);
        return serverSubsRepo.save(sub);
    }

    public boolean isSubscriptionActive(String serverId) {
        return serverSubsRepo.findSubsServerByServerId(serverId)
            .map(ServerSubscribe::isActive)
            .orElse(false);
    }

    public SubsServer getActiveSubscription(String serverId) {
        SubsServer sub = serverSubsRepo.findSubsServerByServerId(serverId)
            .orElseThrow(() -> new SubscriptionExpiredException(serverId));
        if (!ServerSubscribe.isActive(sub)) {
            throw new SubscriptionExpiredException(serverId);
        }
        return sub;
    }

    @Scheduled(fixedRate = 3600000) // every hour
    public void deactivateExpiredSubscriptions() {
        List<SubsServer> active = serverSubsRepo.findAllByActiveTrue();
        active.stream()
            .filter(sub -> !ServerSubscribe.isActive(sub))
            .forEach(sub -> {
                sub.setActive(false);
                serverSubsRepo.save(sub);
            });
    }
}
```

- [ ] **Step 7: Create FilterService**

```java
// service/FilterService.java
package id.gobot.sentinel.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.gobot.sentinel.entity.FilterConfig;
import id.gobot.sentinel.exception.FilterValidationException;
import id.gobot.sentinel.interfaces.FilterStrategy;
import id.gobot.sentinel.repository.FilterConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FilterService {

    @Autowired
    private FilterConfigRepository filterConfigRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public FilterStrategy.FilterResult evaluateMessage(
            String content, String userId, String guildId) {
        FilterConfig config = filterConfigRepository.findByServerId(guildId)
            .orElse(new FilterConfig(guildId));

        if (!config.isEnabled()) return FilterStrategy.FilterResult.pass();

        List<FilterStrategy> filters = buildFilters(config);
        for (FilterStrategy filter : filters) {
            FilterStrategy.FilterResult result = filter.evaluate(content, userId, guildId);
            if (result.isViolation()) return result;
        }
        return FilterStrategy.FilterResult.pass();
    }

    private List<FilterStrategy> buildFilters(FilterConfig config) {
        List<FilterStrategy> filters = new ArrayList<>();
        try {
            List<String> badwords = objectMapper.readValue(
                config.getBadwords(), new TypeReference<>() {});
            List<String> whitelistUsers = objectMapper.readValue(
                config.getWhitelistUsers(), new TypeReference<>() {});
            List<String> whitelistRoles = objectMapper.readValue(
                config.getWhitelistRoles(), new TypeReference<>() {});

            Set<String> badwordsSet = new HashSet<>(badwords);
            Set<String> whitelistUsersSet = new HashSet<>(whitelistUsers);

            filters.add(new WhitelistFilter(whitelistUsersSet));
            filters.add(new BadwordsFilter(badwordsSet));
        } catch (Exception e) {
            throw new FilterValidationException("Failed to parse filter config: " + e.getMessage());
        }
        return filters;
    }

    public void updateBadwords(String serverId, List<String> badwords) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        try {
            config.setBadwords(objectMapper.writeValueAsString(badwords));
            filterConfigRepository.save(config);
        } catch (Exception e) {
            throw new FilterValidationException("Invalid badwords format");
        }
    }

    public void updateWhitelist(String serverId, List<String> roleIds, List<String> userIds) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        try {
            config.setWhitelistRoles(objectMapper.writeValueAsString(roleIds));
            config.setWhitelistUsers(objectMapper.writeValueAsString(userIds));
            filterConfigRepository.save(config);
        } catch (Exception e) {
            throw new FilterValidationException("Invalid whitelist format");
        }
    }

    // Inner classes implementing FilterStrategy (demonstrates polymorphism)
    static class BadwordsFilter implements FilterStrategy {
        private final Set<String> badwords;
        BadwordsFilter(Set<String> badwords) { this.badwords = badwords; }

        @Override
        public FilterResult evaluate(String content, String userId, String guildId) {
            String lower = content.toLowerCase();
            for (String word : badwords) {
                if (lower.contains(word.toLowerCase())) {
                    return FilterResult.violation(1, "Message contains banned word: " + word);
                }
            }
            return FilterResult.pass();
        }
    }

    static class WhitelistFilter implements FilterStrategy {
        private final Set<String> whitelistedUsers;
        WhitelistFilter(Set<String> users) { this.whitelistedUsers = users; }

        @Override
        public FilterResult evaluate(String content, String userId, String guildId) {
            if (whitelistedUsers.contains(userId)) return FilterResult.pass();
            return FilterResult.pass(); // whitelist check passes, other filters continue
        }
    }
}
```

- [ ] **Step 8: Run ViolationService tests**

```bash
./mvnw test -Dtest=ViolationServiceTest -q
```

Expected: `Tests run: 4, Failures: 0, Errors: 0`

- [ ] **Step 9: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/service/ \
        backend/src/test/java/id/gobot/sentinel/service/
git commit -m "feat: add services (DiscordApiService, ViolationService, SubscriptionService, FilterService)"
```

---

## Task 10: Auth Controller Hierarchy

**Files:**
- Create: `controller/auth/AccountAuthentication.java` (abstract)
- Create: `controller/auth/LoginAccount.java`
- Create: `controller/auth/ManageAccount.java`
- Test: `src/test/java/id/gobot/sentinel/controller/AuthControllerTest.java`

- [ ] **Step 1: Write failing tests**

```java
// src/test/java/id/gobot/sentinel/controller/AuthControllerTest.java
package id.gobot.sentinel.controller;

import id.gobot.sentinel.config.JwtUtil;
import id.gobot.sentinel.model.DiscordUserResponse;
import id.gobot.sentinel.model.Token;
import id.gobot.sentinel.service.DiscordApiService;
import id.gobot.sentinel.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DiscordApiService discordApiService;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void loginRedirectsToDiscord() throws Exception {
        when(discordApiService.buildAuthUrl()).thenReturn("https://discord.com/api/oauth2/authorize?test");
        mockMvc.perform(get("/auth/login"))
            .andExpect(status().is3xxRedirection())
            .andExpect(header().string("Location", "https://discord.com/api/oauth2/authorize?test"));
    }

    @Test
    void meEndpointRequiresAuth() throws Exception {
        mockMvc.perform(get("/auth/me"))
            .andExpect(status().isUnauthorized());
    }
}
```

- [ ] **Step 2: Create AccountAuthentication (abstract controller)**

```java
// controller/auth/AccountAuthentication.java
package id.gobot.sentinel.controller.auth;

import id.gobot.sentinel.interfaces.AuthenticationInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class AccountAuthentication implements AuthenticationInterface {

    // Subclasses can @Autowired services they need
}
```

- [ ] **Step 3: Create LoginAccount**

```java
// controller/auth/LoginAccount.java
package id.gobot.sentinel.controller.auth;

import id.gobot.sentinel.config.JwtUtil;
import id.gobot.sentinel.entity.AuthToken;
import id.gobot.sentinel.model.DiscordUserResponse;
import id.gobot.sentinel.model.Token;
import id.gobot.sentinel.model.User;
import id.gobot.sentinel.repository.FilterConfigRepository;
import id.gobot.sentinel.service.DiscordApiService;
import id.gobot.sentinel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/auth")
public class LoginAccount extends AccountAuthentication {

    @Value("${cors.allowed.origins}")
    private String frontendUrl;

    @Autowired
    private DiscordApiService discordApiService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private id.gobot.sentinel.repository.AuthTokenRepository authTokenRepository;

    @Override
    @GetMapping("/login")
    public ResponseEntity<?> login(@RequestParam(required = false) String redirectUri) {
        String authUrl = discordApiService.buildAuthUrl();
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authUrl))
                .build();
    }

    @Override
    @GetMapping("/callback")
    public ResponseEntity<?> callback(@RequestParam String code) {
        Token token = discordApiService.exchangeCode(code);
        DiscordUserResponse discordUser = discordApiService.getCurrentUser(token.getAccessToken());
        User user = userService.saveOrUpdate(discordUser);

        AuthToken authToken = new AuthToken(user.getId(), token.getAccessToken(),
            token.getRefreshToken(), token.getExpiresIn(), token.getTokenType(), token.getScope());
        authTokenRepository.save(authToken);

        String jwt = jwtUtil.generateToken(user.getId());
        String redirectTo = frontendUrl.split(",")[0] + "/auth/callback?token=" + jwt;
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(redirectTo))
                .build();
    }
}
```

You also need the AuthToken repository:

```java
// repository/AuthTokenRepository.java
package id.gobot.sentinel.repository;

import id.gobot.sentinel.entity.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AuthTokenRepository extends JpaRepository<AuthToken, String> {
    Optional<AuthToken> findByUserId(String userId);
}
```

- [ ] **Step 4: Create ManageAccount**

```java
// controller/auth/ManageAccount.java
package id.gobot.sentinel.controller.auth;

import id.gobot.sentinel.config.JwtUtil;
import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.AuthToken;
import id.gobot.sentinel.model.*;
import id.gobot.sentinel.repository.AuthTokenRepository;
import id.gobot.sentinel.service.DiscordApiService;
import id.gobot.sentinel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class ManageAccount extends AccountAuthentication {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthTokenRepository authTokenRepository;

    @Autowired
    private DiscordApiService discordApiService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthUser>> getCurrentUser(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        User user = userService.getById(userId);
        DiscordUserResponse discordUser = new DiscordUserResponse(
            user.getId(), user.getUsername(), user.getIcon(), null, null);
        AuthUser authUser = new AuthUser(new String[]{"identify", "guilds"}, null, discordUser);
        return ResponseEntity.ok(ApiResponse.ok(authUser));
    }

    @GetMapping("/token")
    public ResponseEntity<ApiResponse<Token>> getToken(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        AuthToken authToken = authTokenRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Token not found"));
        Token token = new Token(authToken.getAccessToken(), authToken.getTokenType(),
            authToken.getExpiresIn(), authToken.getRefreshToken(), authToken.getScope());
        return ResponseEntity.ok(ApiResponse.ok(token));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthUser>> refreshToken(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        AuthToken existingToken = authTokenRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Token not found"));
        Token newToken = discordApiService.refreshToken(existingToken.getRefreshToken());
        existingToken.setAccessToken(newToken.getAccessToken());
        existingToken.setRefreshToken(newToken.getRefreshToken());
        authTokenRepository.save(existingToken);
        DiscordUserResponse discordUser = discordApiService.getCurrentUser(newToken.getAccessToken());
        AuthUser authUser = new AuthUser(new String[]{"identify", "guilds"}, null, discordUser);
        return ResponseEntity.ok(ApiResponse.ok(authUser));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        authTokenRepository.findByUserId(userId).ifPresent(authTokenRepository::delete);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @Override
    public ResponseEntity<?> login(String redirectUri) { return ResponseEntity.ok().build(); }

    @Override
    public ResponseEntity<?> callback(String code) { return ResponseEntity.ok().build(); }
}
```

- [ ] **Step 5: Run tests**

```bash
./mvnw test -Dtest=AuthControllerTest -q
```

Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/controller/auth/ \
        backend/src/main/java/id/gobot/sentinel/repository/AuthTokenRepository.java \
        backend/src/test/java/id/gobot/sentinel/controller/
git commit -m "feat: add AccountAuthentication abstract controller → LoginAccount + ManageAccount"
```

---

## Task 11: Server Management Controller Hierarchy

**Files:**
- Create: `controller/server/ServerManagement.java` (abstract)
- Create: `controller/server/ServerNonSubsDashboard.java`
- Create: `controller/server/ServerSubsDashboard.java`

- [ ] **Step 1: Create ServerManagement (abstract)**

```java
// controller/server/ServerManagement.java
package id.gobot.sentinel.controller.server;

import id.gobot.sentinel.interfaces.ServerManagementInterface;
import id.gobot.sentinel.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class ServerManagement implements ServerManagementInterface {

    @Autowired
    protected SubscriptionService subscriptionService;
}
```

- [ ] **Step 2: Create ServerNonSubsDashboard**

```java
// controller/server/ServerNonSubsDashboard.java
package id.gobot.sentinel.controller.server;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.dto.response.SubscriptionResponse;
import id.gobot.sentinel.entity.SubsServer;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/servers")
public class ServerNonSubsDashboard extends ServerManagement {

    @Override
    @GetMapping
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Use /auth/me to check auth status"));
    }

    @PostMapping("/{serverId}/subscribe")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> addSubsServerPage(
            @PathVariable String serverId, Authentication auth) {
        String userId = (String) auth.getPrincipal();
        SubsServer sub = subscriptionService.createSubscription(serverId, userId);
        SubscriptionResponse resp = new SubscriptionResponse(
            sub.getId(), sub.getServerId(),
            sub.getStartTimestamp(), sub.getEndTimestamp(), sub.isActive());
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }
}
```

- [ ] **Step 3: Create ServerSubsDashboard**

```java
// controller/server/ServerSubsDashboard.java
package id.gobot.sentinel.controller.server;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.dto.response.SubscriptionResponse;
import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.exception.SubscriptionExpiredException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/servers")
public class ServerSubsDashboard extends ServerManagement {

    @Override
    @GetMapping("/subscribed")
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Subscribed servers endpoint"));
    }

    @DeleteMapping("/{serverId}")
    public ResponseEntity<ApiResponse<Void>> removeServerPage(
            @PathVariable String serverId, Authentication auth) {
        if (!subscriptionService.isSubscriptionActive(serverId)) {
            throw new SubscriptionExpiredException(serverId);
        }
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/{serverId}/subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> addBotToServerPage(
            @PathVariable String serverId) {
        SubsServer sub = subscriptionService.getActiveSubscription(serverId);
        SubscriptionResponse resp = new SubscriptionResponse(
            sub.getId(), sub.getServerId(),
            sub.getStartTimestamp(), sub.getEndTimestamp(), sub.isActive());
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }
}
```

- [ ] **Step 4: Compile**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/controller/server/
git commit -m "feat: add ServerManagement abstract controller → ServerNonSubsDashboard + ServerSubsDashboard"
```

---

## Task 12: Dashboard Controller Hierarchy

**Files:**
- Create: `controller/dashboard/ServerDashboard.java` (abstract)
- Create: `controller/dashboard/SubsDashboard.java`
- Create: `controller/dashboard/NonSubsDashboard.java`

- [ ] **Step 1: Create ServerDashboard (abstract)**

```java
// controller/dashboard/ServerDashboard.java
package id.gobot.sentinel.controller.dashboard;

import id.gobot.sentinel.interfaces.ServerDashboardInterface;
import id.gobot.sentinel.service.SubscriptionService;
import id.gobot.sentinel.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class ServerDashboard implements ServerDashboardInterface {

    @Autowired
    protected SubscriptionService subscriptionService;

    @Autowired
    protected ViolationService violationService;

    @Override
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> directAuth(String serverId) {
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> directPayment(String serverId) {
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> directServerList() {
        return ResponseEntity.ok().build();
    }

    public abstract ResponseEntity<?> mainPage(String serverId);
}
```

- [ ] **Step 2: Create SubsDashboard**

```java
// controller/dashboard/SubsDashboard.java
package id.gobot.sentinel.controller.dashboard;

import id.gobot.sentinel.dto.request.BadwordsUpdateRequest;
import id.gobot.sentinel.dto.request.WhitelistUpdateRequest;
import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.FilterConfig;
import id.gobot.sentinel.exception.SubscriptionExpiredException;
import id.gobot.sentinel.repository.FilterConfigRepository;
import id.gobot.sentinel.service.FilterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/servers/{serverId}")
public class SubsDashboard extends ServerDashboard {

    @Autowired
    private FilterService filterService;

    @Autowired
    private FilterConfigRepository filterConfigRepository;

    @Override
    @GetMapping("/dashboard")
    public ResponseEntity<?> mainPage(@PathVariable String serverId) {
        if (!subscriptionService.isSubscriptionActive(serverId)) {
            throw new SubscriptionExpiredException(serverId);
        }
        var sub = subscriptionService.getActiveSubscription(serverId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
            "serverId", serverId,
            "subscriptionEnd", sub.getEndTimestamp(),
            "active", true
        )));
    }

    @GetMapping("/whitelist")
    public ResponseEntity<ApiResponse<FilterConfig>> whitelistUserRolesPage(
            @PathVariable String serverId) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        return ResponseEntity.ok(ApiResponse.ok(config));
    }

    @PutMapping("/whitelist")
    public ResponseEntity<ApiResponse<Void>> updateWhitelist(
            @PathVariable String serverId,
            @RequestBody WhitelistUpdateRequest request) {
        filterService.updateWhitelist(serverId, request.getRoleIds(), request.getUserIds());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/badwords")
    public ResponseEntity<ApiResponse<FilterConfig>> customBadwordsListPage(
            @PathVariable String serverId) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        return ResponseEntity.ok(ApiResponse.ok(config));
    }

    @PutMapping("/badwords")
    public ResponseEntity<ApiResponse<Void>> updateBadwords(
            @PathVariable String serverId,
            @RequestBody BadwordsUpdateRequest request) {
        filterService.updateBadwords(serverId, request.getBadwords());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<Object>> realTimeLogsPage(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("serverId", serverId, "wsEndpoint", "/ws")));
    }

    @GetMapping("/punishment")
    public ResponseEntity<ApiResponse<Object>> punishmentConfigurationPage(
            @PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("minorAction", "timeout",
            "mediumAction", "kick", "majorAction", "ban")));
    }
}
```

- [ ] **Step 3: Create NonSubsDashboard**

```java
// controller/dashboard/NonSubsDashboard.java
package id.gobot.sentinel.controller.dashboard;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.dto.response.ViolationResponse;
import id.gobot.sentinel.model.violation.Violation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/servers/{serverId}")
public class NonSubsDashboard extends ServerDashboard {

    @Override
    @GetMapping("/dashboard/preview")
    public ResponseEntity<?> mainPage(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok(
            "Subscribe to unlock full dashboard for server: " + serverId));
    }

    @GetMapping("/violations")
    public ResponseEntity<ApiResponse<List<Violation>>> historyLogs(
            @PathVariable String serverId) {
        List<Violation> violations = violationService.getAllViolations(serverId);
        return ResponseEntity.ok(ApiResponse.ok(violations));
    }
}
```

- [ ] **Step 4: Compile**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/controller/dashboard/
git commit -m "feat: add ServerDashboard abstract controller → SubsDashboard + NonSubsDashboard"
```

---

## Task 13: Payment Controller Hierarchy

**Files:**
- Create: `payment/BaseServerSubsPayment.java` (abstract)
- Create: `payment/SuccessfullServerSubsPayment.java`
- Create: `payment/FailureServerSubsPayment.java`

- [ ] **Step 1: Create BaseServerSubsPayment (abstract)**

```java
// payment/BaseServerSubsPayment.java
package id.gobot.sentinel.payment;

import id.gobot.sentinel.interfaces.ServerSubsPaymentInterface;
import id.gobot.sentinel.repository.ServerSubsRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class BaseServerSubsPayment implements ServerSubsPaymentInterface {

    @Autowired
    protected ServerSubsRepo repository;

    @Autowired
    private SimpMessagingTemplate messageTemplate;

    @Override
    public SimpMessagingTemplate getMessageTemplate() {
        return messageTemplate;
    }
}
```

- [ ] **Step 2: Create SuccessfullServerSubsPayment**

```java
// payment/SuccessfullServerSubsPayment.java
package id.gobot.sentinel.payment;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/payment")
public class SuccessfullServerSubsPayment extends BaseServerSubsPayment {

    @Autowired
    private SubscriptionService subscriptionService;

    @Override
    @GetMapping("/auth")
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Payment auth OK"));
    }

    @Override
    @GetMapping("/auth/{serverId}")
    public ResponseEntity<?> directAuth(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok("Payment auth for: " + serverId));
    }

    @GetMapping("/success")
    public ResponseEntity<ApiResponse<Object>> directPaymentCallback(
            @RequestParam String serverId,
            @RequestParam(required = false) String userId) {
        Optional<SubsServer> existing = repository.findSubsServerByServerId(serverId);
        if (existing.isEmpty() && userId != null) {
            subscriptionService.createSubscription(serverId, userId);
        }
        getMessageTemplate().convertAndSend(
            "/topic/payment/" + serverId,
            Map.of("status", "SUCCESS", "serverId", serverId));
        return ResponseEntity.ok(ApiResponse.ok(
            Map.of("message", "Subscription activated", "serverId", serverId)));
    }
}
```

- [ ] **Step 3: Create FailureServerSubsPayment**

```java
// payment/FailureServerSubsPayment.java
package id.gobot.sentinel.payment;

import id.gobot.sentinel.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payment")
public class FailureServerSubsPayment extends BaseServerSubsPayment {

    @Override
    @GetMapping("/fail-auth")
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Failure payment auth"));
    }

    @Override
    @GetMapping("/fail-auth/{serverId}")
    public ResponseEntity<?> directAuth(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok("Failure auth for: " + serverId));
    }

    @GetMapping("/failure")
    public ResponseEntity<ApiResponse<Object>> directPaymentCallbackCancel(
            @RequestParam String serverId) {
        getMessageTemplate().convertAndSend(
            "/topic/payment/" + serverId,
            Map.of("status", "FAILED", "serverId", serverId));
        return ResponseEntity.ok(ApiResponse.ok(
            Map.of("message", "Payment failed", "serverId", serverId)));
    }

    @GetMapping("/cancel")
    public ResponseEntity<ApiResponse<Object>> directPaymentCallbackError(
            @RequestParam String serverId) {
        getMessageTemplate().convertAndSend(
            "/topic/payment/" + serverId,
            Map.of("status", "CANCELLED", "serverId", serverId));
        return ResponseEntity.ok(ApiResponse.ok(
            Map.of("message", "Payment cancelled", "serverId", serverId)));
    }
}
```

- [ ] **Step 4: Compile**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/payment/
git commit -m "feat: add BaseServerSubsPayment abstract → SuccessfulServerSubsPayment + FailureServerSubsPayment"
```

---

## Task 14: WebSocket — BaseSocket Hierarchy

**Files:**
- Create: `config/WebSocketConfig.java`
- Create: `config/WebSocketSecurityConfig.java`
- Create: `socket/BaseSocket.java` (abstract)
- Create: `socket/DiscordSocket.java`
- Create: `socket/ViolationSocket.java`

- [ ] **Step 1: Create WebSocketConfig**

```java
// config/WebSocketConfig.java
package id.gobot.sentinel.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
```

- [ ] **Step 2: Create WebSocketSecurityConfig**

```java
// config/WebSocketSecurityConfig.java
package id.gobot.sentinel.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.socket.AbstractSecurityWebSocketMessageBrokerConfigurer;
import org.springframework.security.messaging.access.intercept.MessageSecurityMetadataSourceRegistry;

@Configuration
public class WebSocketSecurityConfig extends AbstractSecurityWebSocketMessageBrokerConfigurer {

    @Override
    protected void configureInbound(MessageSecurityMetadataSourceRegistry messages) {
        messages.anyMessage().permitAll();
    }

    @Override
    protected boolean sameOriginDisabled() {
        return true;
    }
}
```

- [ ] **Step 3: Create BaseSocket (abstract)**

```java
// socket/BaseSocket.java
package id.gobot.sentinel.socket;

import id.gobot.sentinel.interfaces.SocketInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;

public abstract class BaseSocket implements SocketInterface {

    private final SimpMessagingTemplate messageTemplate;

    @Autowired
    protected BaseSocket(SimpMessagingTemplate messageTemplate) {
        this.messageTemplate = messageTemplate;
    }

    @Override
    public SimpMessagingTemplate getMessageTemplate() {
        return messageTemplate;
    }

    public String getDiscordBaseURL() {
        return "https://discord.com/api/v10";
    }
}
```

- [ ] **Step 4: Create DiscordSocket**

```java
// socket/DiscordSocket.java
package id.gobot.sentinel.socket;

import id.gobot.sentinel.dto.response.ServerResponse;
import id.gobot.sentinel.model.server.Server;
import id.gobot.sentinel.repository.ServerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Optional;

@Controller
public class DiscordSocket extends BaseSocket {

    @Value("${discord.client.id:}")
    private String clientToken;

    @Autowired
    private ServerRepository serverRepository;

    @Autowired
    public DiscordSocket(SimpMessagingTemplate template) {
        super(template);
    }

    @MessageMapping("/server/info")
    public void handleServerInfo() {
        getMessageTemplate().convertAndSend("/topic/server/info",
            "Discord connection active");
    }

    @MessageMapping("/server/member/{userId}")
    public void handleMemberInfo(String userId) {
        getMessageTemplate().convertAndSend("/topic/server/member/" + userId,
            "Member info: " + userId);
    }

    private ServerResponse getInfoServer(String serverId) {
        Optional<Server> server = serverRepository.findById(serverId);
        return server.map(s -> new ServerResponse(s.getId(), s.getName(),
            s.getIconURL(), true, s.getOwnerId())).orElse(null);
    }
}
```

- [ ] **Step 5: Create ViolationSocket**

```java
// socket/ViolationSocket.java
package id.gobot.sentinel.socket;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.interfaces.ViolationSocketInterface;
import id.gobot.sentinel.model.UserMessage;
import id.gobot.sentinel.model.violation.Violation;
import id.gobot.sentinel.repository.ViolationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ViolationSocket extends BaseSocket implements ViolationSocketInterface {

    @Autowired
    private ViolationRepo repository;

    @Autowired
    public ViolationSocket(SimpMessagingTemplate template) {
        super(template);
    }

    @MessageMapping("/violations/all")
    @Override
    public void handleAllViolations(Integer page) {
        List<Violation> all = repository.findAll();
        getMessageTemplate().convertAndSend("/topic/violations", all);
    }

    @MessageMapping("/violations/get")
    @Override
    public void handleViolation(String id) {
        repository.findById(id).ifPresent(v ->
            getMessageTemplate().convertAndSend("/topic/violations/" + id, v));
    }

    @MessageMapping("/violations/add")
    public void handleAddViolation(@Payload UserMessage message) {
        Violation v = Violation.create(1, message.getUserId(), message.getContent());
        v.setGuildId(message.getId());
        Violation saved = repository.save(v);
        getMessageTemplate().convertAndSend("/topic/violations", saved);
    }

    @MessageMapping("/violations/remove")
    public void handleRemoveViolation(String id) {
        repository.deleteById(id);
        getMessageTemplate().convertAndSend("/topic/violations/removed", id);
    }
}
```

- [ ] **Step 6: Compile**

```bash
./mvnw clean compile -q
```

Expected: `BUILD SUCCESS`

- [ ] **Step 7: Commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/socket/ \
        backend/src/main/java/id/gobot/sentinel/config/WebSocketConfig.java \
        backend/src/main/java/id/gobot/sentinel/config/WebSocketSecurityConfig.java
git commit -m "feat: add WebSocket layer (BaseSocket abstract → DiscordSocket + ViolationSocket)"
```

---

## Task 15: Bot Internal API Endpoints

**Files:**
- Create: `controller/bot/BotApiController.java`

- [ ] **Step 1: Create bot API endpoints (bot uses API key, not JWT)**

```java
// controller/bot/BotApiController.java
package id.gobot.sentinel.controller.bot;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.FilterConfig;
import id.gobot.sentinel.interfaces.FilterStrategy;
import id.gobot.sentinel.model.violation.Violation;
import id.gobot.sentinel.repository.FilterConfigRepository;
import id.gobot.sentinel.service.FilterService;
import id.gobot.sentinel.service.SubscriptionService;
import id.gobot.sentinel.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/bot")
public class BotApiController {

    @Value("${bot.api.key}")
    private String expectedApiKey;

    @Autowired
    private FilterService filterService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private ViolationService violationService;

    @Autowired
    private FilterConfigRepository filterConfigRepository;

    private ResponseEntity<ApiResponse<Void>> unauthorizedResponse() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.error("Invalid bot API key"));
    }

    @PostMapping("/filter/evaluate")
    public ResponseEntity<ApiResponse<FilterStrategy.FilterResult>> evaluateMessage(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @RequestParam String guildId,
            @RequestParam String userId,
            @RequestParam String content) {
        if (!expectedApiKey.equals(apiKey)) return ResponseEntity.status(401)
            .body(ApiResponse.error("Unauthorized"));
        FilterStrategy.FilterResult result = filterService.evaluateMessage(content, userId, guildId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/config/{guildId}")
    public ResponseEntity<ApiResponse<FilterConfig>> getConfig(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @PathVariable String guildId) {
        if (!expectedApiKey.equals(apiKey)) return ResponseEntity.status(401)
            .body(ApiResponse.error("Unauthorized"));
        Optional<FilterConfig> config = filterConfigRepository.findByServerId(guildId);
        return ResponseEntity.ok(ApiResponse.ok(config.orElse(new FilterConfig(guildId))));
    }

    @GetMapping("/subscription/{guildId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkSubscription(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @PathVariable String guildId) {
        if (!expectedApiKey.equals(apiKey)) return ResponseEntity.status(401)
            .body(ApiResponse.error("Unauthorized"));
        boolean active = subscriptionService.isSubscriptionActive(guildId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("active", active, "guildId", guildId)));
    }

    @PostMapping("/violation/{guildId}")
    public ResponseEntity<ApiResponse<Violation>> reportViolation(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @PathVariable String guildId,
            @RequestBody ViolationRequest request) {
        if (!expectedApiKey.equals(apiKey)) return ResponseEntity.status(401)
            .body(ApiResponse.error("Unauthorized"));
        Violation v = violationService.addViolation(guildId, request);
        return ResponseEntity.ok(ApiResponse.ok(v));
    }
}
```

- [ ] **Step 2: Full compile and test run**

```bash
./mvnw clean test -q
```

Expected: `BUILD SUCCESS` with all tests passing

- [ ] **Step 3: Start the application to verify startup**

```bash
# Ensure MySQL is running: mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS sentinel_bot;"
./mvnw spring-boot:run &
sleep 10
curl -s http://localhost:8080/auth/login -v 2>&1 | grep "Location:"
kill %1
```

Expected: `Location: https://discord.com/api/oauth2/authorize?...`

- [ ] **Step 4: Final commit**

```bash
git add backend/src/main/java/id/gobot/sentinel/controller/bot/
git commit -m "feat: add BotApiController for Discord.js internal API"
```

---

## Self-Review

**Spec coverage check:**
- ✅ Encapsulation: All fields private with getters/setters (Lombok @Getter/@Setter)
- ✅ Abstract classes: Violation, Server, AccountAuthentication, ServerManagement, ServerDashboard, BaseSocket, BaseServerSubsPayment (7 total)
- ✅ Interfaces: ViolationInterface, AuthenticationInterface, ServerManagementInterface, ServerDashboardInterface, ServerSubsPaymentInterface, SocketInterface, ViolationSocketInterface, FilterStrategy, ViolationRepo, ServerSubsRepo (10 total)
- ✅ Inheritance: 5 hierarchies implemented
- ✅ Polymorphism: Violation.create() static factory + FilterStrategy list iteration + controller hierarchy
- ✅ Static method: Violation.create(), Violation.getTotalViolationCount(), ServerSubscribe.isActive()
- ✅ Collection Framework: ArrayList (violations list), HashSet (badwords), HashMap (violationCache)
- ✅ Custom Exceptions: 4 exception classes + GlobalExceptionHandler
- ✅ Class Relationships: Association (User↔Server), Aggregation (ServerSubscribe↔Violations), Composition (Server↔FilterConfig)
- ✅ MVC/Clean Architecture: Controller → Service → Repository layering
- ✅ Database: MySQL + Spring JPA with entity inheritance
- ✅ REST API: 25+ endpoints
- ✅ WebSocket: STOMP over SockJS

**Type consistency verified:** All types used in later tasks (e.g., `FilterStrategy.FilterResult`, `ApiResponse<T>`, `Violation.create()`) are defined in earlier tasks.
