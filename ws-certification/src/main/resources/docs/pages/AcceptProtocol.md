# Accept Protocol

## Overview

Tests accepting a WebSocket connection with a valid subprotocol.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/acceptProtocol` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionUpgradeRequest` | Accepts with first requested subprotocol |

## Usage Example

```java
Response result = ClientBuilder.newClient()
    .target("http://localhost:8765/extension/api/{routingId}/acceptProtocol")
    .request()
    .header("Connection", "Upgrade")
    .header("Upgrade", "websocket")
    .header("Sec-WebSocket-Key", "key")
    .header("Sec-WebSocket-Version", 13)
    .header("Sec-WebSocket-Protocol", "abc, def")
    .get();

// result.getStatus() == 101
// result.getHeaderString("Sec-WebSocket-Protocol") == "abc"
```

## Related Pages

- [Accept Invalid Protocol](pages/AcceptInvalidProtocol.md)
- [Accept With Headers](pages/AcceptWithHeaders.md)
- [Home](../README.md)

