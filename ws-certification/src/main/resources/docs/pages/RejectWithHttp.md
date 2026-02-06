# Reject With HTTP

## Overview

Tests rejecting a WebSocket upgrade request with an HTTP response.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/rejectWithHttp` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionUpgradeRequest` | Rejects with HTTP 444 and body "Secret!" |

## Usage Example

```java
Response result = ClientBuilder.newClient()
    .target("http://localhost:8765/extension/api/{routingId}/rejectWithHttp")
    .request()
    .header("Connection", "Upgrade")
    .header("Upgrade", "websocket")
    .header("Sec-WebSocket-Key", "key")
    .header("Sec-WebSocket-Version", 13)
    .get();

// result.getStatus() == 444
// result.readEntity(String.class) == "Secret!"
```

## Related Pages

- [Accept With Headers](pages/AcceptWithHeaders.md)
- [Accept Protocol](pages/AcceptProtocol.md)
- [Home](../README.md)

