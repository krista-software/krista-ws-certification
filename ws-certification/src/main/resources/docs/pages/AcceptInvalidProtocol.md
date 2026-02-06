# Accept Invalid Protocol

## Overview

Tests handling of invalid subprotocol acceptance (for error testing).

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/acceptInvalidProtocol` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionUpgradeRequest` | Attempts to accept with non-requested protocol |

## Usage Example

```java
Response result = ClientBuilder.newClient()
    .target("http://localhost:8765/extension/api/{routingId}/acceptInvalidProtocol")
    .request()
    .header("Connection", "Upgrade")
    .header("Upgrade", "websocket")
    .header("Sec-WebSocket-Key", "key")
    .header("Sec-WebSocket-Version", 13)
    .header("Sec-WebSocket-Protocol", "abc, def")
    .get();

// result.getStatus() == 500
// Error: "Not requested subprotocol: ..."
```

## Error Handling

This endpoint intentionally triggers an error by accepting a subprotocol that was not requested by the client.

## Related Pages

- [Accept Protocol](pages/AcceptProtocol.md)
- [Reject With HTTP](pages/RejectWithHttp.md)
- [Home](../README.md)

