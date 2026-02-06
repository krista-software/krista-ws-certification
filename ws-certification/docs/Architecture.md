# Ws Certification Extension – Architecture

## 1. Overview

The **Ws Certification** extension is a Krista platform extension that validates WebSocket interoperability. It provides a controlled set of WebSocket catalog requests used to certify client and server behavior around:

- Echo (text and binary)
- Ping/pong (auto and manual)
- Close semantics (client/server, with/without reasons)
- Request URI and headers handling
- Subprotocol negotiation
- Authentication integration

This document describes the extension’s architecture, key layers, error scenarios, and performance characteristics.

## 2. High-Level Architecture

The extension is built as a small, self-contained module with three main production classes:

- `WsCertificationExtension` – extension entry point and domain definition
- `WsCertificationRequestAuthenticator` – authentication adapter
- `WsCertificationProtocolHandler` – catalog request handler for WebSocket scenarios

### 2.1 Component Diagram

<augment_code_snippet mode="EXCERPT">
````mermaid
flowchart LR
    Client((Client))
    subgraph Krista_Platform
      subgraph Ws_Certification_Extension
        Ext[WsCertificationExtension]
        Auth[WsCertificationRequestAuthenticator]
        Handler[WsCertificationProtocolHandler]
      end

      AC[AuthorizationContext]
      AP[AccountProvider]
      WS[WsProtocol / WsEvent API]
    end

    Client --> WS
    WS --> Handler
    Handler --> AC
    Ext --> Auth
    Auth --> AC
    Auth --> AP
````
</augment_code_snippet>

## 3. Layered Architecture

### 3.1 Presentation / API Layer

**Responsibility**: Expose catalog requests and map them to WebSocket protocol events.

- Implemented by `WsCertificationProtocolHandler` methods annotated with `@ApiRequest(pathElement = ..., protocol = WsProtocol.PROTOCOL_NAME)`.
- Request IDs (paths):
  - `echo`
  - `clientPingPongAuto`
  - `clientPingPongManual`
  - `serverPingPongManual`
  - `clientCloseWithoutReason`
  - `clientCloseWithReason`
  - `serverCloseWithoutReason`
  - `serverCloseWithReason`
  - `openWithExtraSubPath`
  - `rejectWithHttp`
  - `acceptWithHeaders`
  - `acceptProtocol`
  - `acceptInvalidProtocol`
  - `authentication`

The API layer does not perform domain persistence or long-running workflows; it orchestrates WebSocket behavior per request.

### 3.2 Catalog / Domain Layer

**Responsibility**: Define Krista catalog metadata and invoker fields.

- `WsCertificationExtension` is annotated with:
  - `@Extension(implementingDomainIds = "catEntryDomain_c2394eb0-02d9-4916-a3dc-909b1c631ea0", requireWorkspaceAdminRights = true)`
  - `@Domain(id = "catEntryDomain_c2394eb0-02d9-4916-a3dc-909b1c631ea0", name = "SDK", ecosystemId = "catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9", ecosystemName = "Krista", ecosystemVersion = "41d20d96-9154-4f8e-a3ad-a435674fba5d")`
  - `@Field.Text(name = "Account Email")` defining a configurable field for authenticating users.

The extension exposes an **authenticator invoker** via:

- `@InvokerRequest(InvokerRequest.Type.AUTHENTICATOR)` on `getRequestAuthenticator()`.

This ties the catalog entry to a concrete authentication strategy.

### 3.3 Service / Business Logic Layer

**Responsibility**: Centralize WebSocket behavior per scenario.

- Implemented in `WsCertificationProtocolHandler`:
  - Echo handling (text and binary)
  - Ping/pong behavior (auto vs manual)
  - Close codes and reasons
  - HTTP-level rejection (`rejectWithHttp`)
  - Header echoing (`acceptWithHeaders`)
  - Subprotocol selection (`acceptProtocol`, `acceptInvalidProtocol`)
  - Authentication verification (`authentication`)

Each method:
- Accepts a `ProtoRequest` (cast to `WsEvent`).
- Inspects the runtime type (`WsConnectionUpgradeRequest`, `WsConnectionOpened`, `WsBinaryMessageReceived`, `WsTextMessageReceived`, `WsPingReceived`, `WsPongReceived`, `WsConnectionClosed`).
- Mutates the connection (accept, close, ping, pong) and/or writes responses.

### 3.4 Integration Layer

**Responsibility**: Bridge to Krista platform services.

- `WsCertificationRequestAuthenticator` integrates with:
  - `AuthorizationContext` – to mark the active account.
  - `RequestContext` – to access request-scoped information.
  - `AccountProvider` – to resolve accounts by email.
  - `InvokerAttributeProvider<String>` – to read the configured `Account Email` value.

- `WsCertificationProtocolHandler` uses `AuthorizationContext` in the `authentication` request to read the authenticated account and return its person name.

This layer has no persistence or external I/O beyond the Krista SDK.

### 3.5 Infrastructure / Build Layer

**Responsibility**: Build and package the extension.

- `build.gradle` (module `ws-certification`):
  - `java-library` plugin.
  - Java 21 source/target compatibility.
  - Shaded JAR (`ws_certification-extension`) built from the runtime classpath.
  - Test dependencies for WebSocket/JAX-RS clients.

No custom configuration files (`src/main/resources`) are present; configuration is purely annotation-/field-based.

## 4. Error Scenarios

### 4.1 URL and Routing Issues

- **Invalid or unknown routing ID**
  - Symptom: HTTP error when connecting to `ws://<HOST>/extension/api/<ROUTING_ID>/<RequestID>`.
  - Cause: Routing ID does not map to a deployed instance of the extension.
  - Mitigation: Verify routing configuration in the Krista appliance.

- **Missing request ID**
  - Symptom: Error like `Invalid URL ...: No request id found!` (from platform layer).
  - Cause: URL does not contain a valid `pathElement` after the routing ID.
  - Mitigation: Always append one of the supported request IDs (e.g. `/echo`).

- **Unknown request ID**
  - Symptom: Error `No request defined in extension for URI ...`.
  - Cause: Request path does not match any `@ApiRequest`.
  - Mitigation: Use one of the documented request IDs.

### 4.2 Authentication Failures

- **Unauthenticated user**
  - Endpoint: `/authentication`.
  - Symptom: Response body `User is not authenticated!`.
  - Root causes:
    - `Account Email` field is not configured.
    - Email does not resolve to an account via `AccountProvider.lookupAccount`.
    - Upstream authentication / invoker configuration is missing.
  - Mitigation:
    - Configure a valid `Account Email` for the extension instance.
    - Ensure the account exists and is active.

### 4.3 WebSocket Protocol Errors

- **Frame size too large** (echo scenario)
  - Symptom: Connection closes with a `TOO_BIG` or implementation-defined close code.
  - Cause: Client sends text or binary frames exceeding server limits.
  - Mitigation:
    - Limit frame sizes in clients.
    - Adjust server buffer or message size limits where permitted.

- **Subprotocol mismatch**
  - With `acceptInvalidProtocol`, the server accepts with a random protocol not requested by the client.
  - Symptom: Client-side error like `Not requested subprotocol: <protocol>` or handshake failure.
  - Mitigation:
    - Use `acceptProtocol` instead for compliance.
    - Ensure the requested `Sec-WebSocket-Protocol` list matches what the server expects.

### 4.4 Header Handling Issues

- **Missing echoed headers**
  - Endpoint: `acceptWithHeaders`.
  - Symptom: Certain headers not present in the upgrade response.
  - Cause: Only headers with names starting with `X-Header-` (case-insensitive) are propagated; others are ignored.
  - Mitigation:
    - Prefix cert headers with `X-Header-` when running certification tests.

## 5. Performance Characteristics & Limitations

The extension is intended as a **certification harness**, not as a high-throughput business service, but tests exercise performance-related aspects:

- Supports:
  - Large text and binary frames.
  - Continuous frames (fragmented messages).
  - Ping/pong flows and manual pings.

- Limitations:
  - Maximum frame size is bounded by server configuration; exceeding it triggers close with a `TOO_BIG`-style code.
  - Frequent ping/pong or large continuous messages may stress server resources.

### 5.1 Performance Diagram (Conceptual)

<augment_code_snippet mode="EXCERPT">
````mermaid
sequenceDiagram
    participant C as Client
    participant W as WsCertificationProtocolHandler
    participant S as ServerRuntime

    C->>S: WebSocket Upgrade (/echo)
    S->>W: WsConnectionUpgradeRequest
    W->>S: accept()
    C-->>S: Large Text/Binary Frames
    S-->>W: WsTextMessageReceived / WsBinaryMessageReceived
    W-->>S: writeResponse(echo)
    S-->>C: Echoed frames
    Note over C,S: If size exceeds limit, S closes connection (TOO_BIG)
````
</augment_code_snippet>

## 6. Summary

The Ws Certification extension is a thin, targeted extension that:

- Exposes WebSocket catalog requests as small, stateless handlers.
- Delegates authentication and account resolution to Krista platform services.
- Has no internal data persistence or external integrations beyond Krista SDK.
- Serves as a robust test harness for validating WebSocket interoperability (echo, ping/pong, close codes, headers, subprotocols, authentication) under realistic conditions.

