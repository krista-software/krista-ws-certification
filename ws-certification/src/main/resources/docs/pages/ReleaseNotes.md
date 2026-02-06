# Release Notes

## Version 3.5.7

**Release Date:** February 2026
**Developer:** Vrushali Gaikwad

### Overview

WS Certification Extension v3.5.7 is a WebSocket protocol testing and certification harness for the Krista SDK ecosystem.

---

### Features

#### Echo Operations
- **Echo** - Echo text and binary messages with support for large frames (up to 64KB) and continuation frames

#### Ping/Pong Operations
- **Client Ping Pong Auto** - Automatic pong response to client-initiated ping frames
- **Client Ping Pong Manual** - Manual pong response with binary echo
- **Server Ping Pong Manual** - Server-initiated ping with pong handling

#### Close Operations
- **Client Close Without Reason** - Client-initiated close without reason phrase
- **Client Close With Reason** - Client-initiated close with custom reason phrase
- **Server Close Without Reason** - Server-initiated close without reason phrase
- **Server Close With Reason** - Server-initiated close with custom reason phrase

#### Connection Management
- **Open With Extra Sub Path** - Handle connections with extra sub-paths and query parameters
- **Reject With HTTP** - Reject WebSocket upgrade with custom HTTP response

#### Protocol Handling
- **Accept With Headers** - Accept connection with custom response headers
- **Accept Protocol** - Accept connection with valid subprotocol negotiation
- **Accept Invalid Protocol** - Test invalid protocol handling for error scenarios

#### Authentication
- **Authentication Request** - Verify authentication credentials using "test" scheme

---

### Technical Specifications

| Property | Value |
|----------|-------|
| **Java Version** | 21 |
| **Implementation Model** | Krista:3.0 |
| **Protocol** | WebSocket (WsProtocol) |
| **Domain** | SDK |
| **Ecosystem** | Krista |

---

### Dependencies

| Dependency | Version |
|------------|---------|
| `krista-apis` | 1.0.118 |
| `hk2-api` | 2.6.1 |
| `jakarta.websocket-api` | 2.1.0 |

---

### Configuration

| Field | Type | Description |
|-------|------|-------------|
| Account Email | Text | Email address for authentication |

---

### Related Pages

- [Extension Configuration](pages/ExtensionConfiguration.md)
- [Authentication](pages/Authentication.md)
- [Home](../README.md)

