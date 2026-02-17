**How to Renew Certificates (Keys) and Send to FedNow**

This service uses RSA key pairs for signing. When a key is expiring, you should rotate (renew) it and send the new public key to FedNow.

**Key Rotation (Certificate Renewal):**

- The service automatically checks for expiring keys and generates replacements via the scheduled `KeyRotationScheduler` (runs daily).
- You can also trigger key rotation manually by calling the key rotation method in `KeyRotationScheduler` or by restarting the service (if a key is near expiry, it will be rotated on startup).

**How to get the new public key:**

1. After rotation, the new key will be stored in the H2 database (`fednow_keys` table) with a new `key_id` and its public key in PEM format.
2. You can query the DB directly or add an endpoint to fetch the public key. Example SQL:
	```sql
	SELECT key_id, public_key FROM fednow_keys WHERE expires_on > CURRENT_DATE;
	```
3. Copy the new public key (PEM format) for the rotated key.

**How to send the new key to FedNow:**

1. Follow FedNow's onboarding or key update process (typically via their portal or secure API).
2. Upload or transmit the new public key (PEM) and associated key ID as required by FedNow.
3. Confirm with FedNow that the new key is registered before using it for production signing.

**Note:** Never send private key material—only the public key and key ID.

---
**How to Sign and Verify Messages**

This project uses RSA keys to sign and verify messages. Signing is handled by `SigningService` and cryptographic operations by `CryptoUtil`.

**Signing a message (Java):**

```java
// Example: Sign a message using SigningService
String payload = "<GetAllActiveFedNowKeys>test</GetAllActiveFedNowKeys>";
String keyId = "local-test-1"; // or another valid keyId
String signature = signingService.signPayload(payload, keyId); // returns Base64 signature
String composite = payload + "::" + keyId + "::" + signature;
```

**Verifying a message (Java):**

```java
// Example: Verify a signed message using SigningService
String[] parts = composite.split("::");
String payload = parts[0];
String keyId = parts[1];
String signature = parts[2];
boolean valid = signingService.verifySignature(payload, signature, keyId);
```

**Manual verification (using openssl):**

1. Save the public key (from the DB or logs) to a file, e.g. `pub.pem`.
2. Save the payload to `payload.txt` and the Base64 signature to `sig.b64`.
3. Decode the signature: `base64 -d sig.b64 > sig.bin`
4. Verify:
	```sh
	openssl dgst -sha256 -verify pub.pem -signature sig.bin payload.txt
	```

**Signing via API (curl):**

See usage examples below to publish a signed message via REST or Jersey endpoints. The service will sign the payload and publish it to the queue.

---
**Usage Examples: Publish Signed Message**

To publish a signed message with an arbitrary payload via the REST controller:

```
curl -X POST \
	-H "Content-Type: text/plain" \
	--data '<GetAllActiveFedNowKeys>test</GetAllActiveFedNowKeys>' \
	http://localhost:8080/api/publish-signed-message
```

To publish a signed message via the Jersey resource (form param):

```
curl -X POST \
	-d 'payload=<GetAllActiveFedNowKeys>test</GetAllActiveFedNowKeys>' \
	http://localhost:8080/jersey/publish-signed-message
```

Both endpoints will sign and publish the message to the internal queue. The payload can be any string (including XML).
# FedNowService

**Summary:** This Spring Boot service is a prototype for FedNow message handling. It demonstrates in-memory MQ publish/consume (embedded ActiveMQ), H2 persistence (schema + seed), simple key management with signing/verification, scheduled healthchecks and key rotation, and basic handlers for a few ISO20022-like message flows.

**Architecture**

Mermaid diagram (recommended view):

```mermaid
flowchart LR
	Browser[Browser / Client]
	API[REST / Jersey]
	Controller[Spring Controller / Jersey Resource]
	SignedService[SignedMessagingService]
	SigningSvc[SigningService]
	KeySvc[KeyService (in-memory cache + DB)]
	Crypto[CryptoUtil]
	MQ[ActiveMQ (fednow.queue)]
	Listener[QueueListener]
	Handler[MessageHandlerService]
	DB[H2 Database]
	Scheduler[KeyRotationScheduler \nHealthCheckService]

	Browser --> API
	API --> Controller
	Controller --> SignedService
	SignedService -->|select key & sign| SigningSvc
	SigningSvc --> Crypto
	SigningSvc --> KeySvc
	KeySvc --> DB
	SignedService -->|publish composite payload| MQ
	MQ --> Listener
	Listener --> Handler
	Handler --> DB
	Scheduler --> SigningSvc
	Scheduler --> KeySvc

	classDef infra fill:#f3f4f6,stroke:#111111,stroke-width:1px;
	class MQ,DB infra;
```

ASCII fallback:

```
Browser -> REST/Jersey -> Controller -> SignedMessagingService
	SignedMessagingService -> SigningService -> CryptoUtil
	SigningService -> KeyService -> H2 DB
	SignedMessagingService -> ActiveMQ (fednow.queue)
	ActiveMQ -> QueueListener -> MessageHandlerService -> H2 DB
	KeyRotationScheduler & HealthCheckService -> SigningService / KeyService
```


**Implemented Features:**
- **JMS (in-memory):** embedded Apache ActiveMQ broker used for publish/subscribe and integration tests.
- **Persistence:** H2 database with `schema.sql` and `data.sql` for schema and seed data (table `fednow_keys`, `health_check`, `message_record`).
- **Key management:** `FedNowKey` entity + `KeyService` in-memory cache; keys persisted in DB and reloaded on startup.
- **Signing & Verification:** RSA key generation and sign/verify in `CryptoUtil` and `SigningService` (keys stored as `pub::priv` in `key_material` for local keys).
- **Signed messaging:** `SignedMessagingService` signs outgoing messages and `QueueListener` verifies incoming messages. Message carry format is a simple composite: `payload::keyId::signature` (demo only).
- **Scheduling:** `HealthCheckService` runs a scheduled ping every minute; `KeyRotationScheduler` checks and rotates expiring keys (daily scheduled job).
- **Message handling:** `MessageHandlerService` persists incoming messages (classifies basic types: `GetAllActiveFedNowKeys`, `pacs.009`, `camt.060`, `camt.052`).
- **Tests:** unit and integration tests covering signing, key rotation, and an MQ integration flow.

**Key Files**
- `src/main/java/com/example/fednow/security/SigningService.java` — key generation, sign/verify helper.
- `src/main/java/com/example/fednow/security/CryptoUtil.java` — RSA encode/decode, sign, verify.
- `src/main/java/com/example/fednow/service/SignedMessagingService.java` — signs and publishes messages to the queue.
- `src/main/java/com/example/fednow/listener/QueueListener.java` — JMS listener that verifies signatures and delegates to message handler.
- `src/main/java/com/example/fednow/service/KeyService.java` — in-memory cache + DB persistence for keys.
- `src/main/resources/schema.sql` and `src/main/resources/data.sql` — DB schema and seed data.
- `src/test/java/com/example/fednow/integration/MQIntegrationTest.java` — integration test that generates a signing key and verifies a signed message is persisted.

**Message format (demo)**
- Outgoing messages are sent as: `payload::keyId::signature` where `signature` is Base64(SHA256withRSA(payload bytes)). This is a simplified transport for tests; real ISO20022 XML payloads and explicit signature containers are out-of-scope for this prototype.

**How to build & run**
1. Build and run tests:

```bash
mvn test
```

2. Run application locally:

```bash
mvn spring-boot:run
```

3. The app exposes a minimal REST/Jersey surface and uses an embedded JMS queue named `fednow.queue`.

**Notes & gotchas**
- Seed data (`data.sql`) intentionally contains only a public-placeholder for `local-test-1` by default — integration tests create and register a signing key programmatically during test setup to avoid shipping private material in the repository.
- The current message classification is simplistic (substring checks). Replace with proper ISO20022 XML parsing for production use.
- Signing key material is persisted as a simple `pub::priv` string in the DB for demo convenience; store private keys securely (HSM, vault) in real deployments.

**Next steps / improvements**
- Replace composite message carrier with proper XML + signature container (XML Signature over ISO20022 payloads).
- Use secure key storage (HSM or secrets vault) and protect private material; persist only public keys in DB for external keys.
- Add more comprehensive tests for message flows (`pacs.009`, `camt.060`, `camt.052`) and error handling.

---
**Continuous Integration (GitHub Actions)**

- A GitHub Actions workflow is included at `.github/workflows/maven.yml` which runs `mvn -B test` on push and pull requests across JDKs 11, 17, and 18.
- To run the same checks locally (non-interactive):

```bash
mvn -B test
```

**CI & Key handling notes**

- Do **not** commit private key material into the repository. The integration tests in this project programmatically generate and register signing keys during test setup so private keys are not stored in source control.
- If CI needs private material for a constrained scenario, store it as encrypted GitHub Actions secrets and load them into the test runtime (into an ephemeral keystore) — do not persist secrets to disk or the repository.

Generated: February 14, 2026

---

## Using the ActiveMQ Web Console (mqadmin)

This project can be configured to use an external ActiveMQ broker with the web admin console (mqadmin) for queue monitoring and management.

### How to set up and use mqadmin:

1. **Download and Start ActiveMQ:**
   - Go to https://activemq.apache.org/components/classic/download/
   - Download the latest "apache-activemq-x.x.x" release.
   - Extract the archive.
   - In a terminal, run:
     ```bash
     cd apache-activemq-*/bin
     ./activemq start
     ```
   - The web console will be available at [http://localhost:8161/admin](http://localhost:8161/admin) (default user/pass: admin/admin).

2. **Configure Spring Boot to use the external broker:**
   - In `src/main/resources/application.yaml`, set:
     ```yaml
     spring:
       activemq:
         broker-url: tcp://localhost:61616
         user: admin
         password: admin
         in-memory: false
         pooled: true
     ```
   - Remove or comment out any embedded broker configuration in your Java config (the `BrokerService` bean in `JmsConfig.java` should be removed).

3. **Restart your Spring Boot application.**
   - The app will now connect to the external broker, and you can use the web console at [http://localhost:8161/admin](http://localhost:8161/admin) to monitor queues and messages.

**Note:**
- The embedded broker (in-memory) does not support the web admin console. You must use the standalone ActiveMQ server for mqadmin access.
- The web console is useful for inspecting, sending, and deleting messages, and for monitoring queue activity during development and testing.

---

## Using the H2 Database Web Console

This project uses an in-memory H2 database for local development and testing. You can access and inspect the database using the H2 web console.

### How to enable and use the H2 console:

1. **Configuration:**
   - The H2 console is enabled by default in `src/main/resources/application.yaml`:
     ```yaml
     spring:
       h2:
         console:
           enabled: true
           path: /h2-console
     ```
   - If you change the path, update the URL accordingly.

2. **Access the console:**
   - Start the Spring Boot application:
     ```bash
     mvn spring-boot:run
     ```
   - Open your browser and go to [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

3. **JDBC URL and credentials:**
   - Use the following settings to connect:
     - **JDBC URL:** `jdbc:h2:mem:fednowdb`
     - **User Name:** `sa`
     - **Password:** *(leave blank)*

4. **Usage notes:**
   - The H2 database is in-memory and will be reset on application restart.
   - You can inspect tables, run SQL queries, and view data for debugging and development.

**Note:**
- The H2 console is only enabled for local development. Do not enable it in production environments.

## run local build
mvn clean install -Dspring.profiles.active=test

---
