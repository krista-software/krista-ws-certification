# Accept With Headers

## Overview

Tests accepting a WebSocket connection with custom response headers.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/acceptWithHeaders` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionUpgradeRequest` | Accepts with echoed headers + custom header |

## Usage Example

```java
Response result = ClientBuilder.newClient()
    .target("http://localhost:8765/extension/api/{routingId}/acceptWithHeaders")
    .request()
    .header("Connection", "Upgrade")
    .header("Upgrade", "websocket")
    .header("Sec-WebSocket-Key", "key")
    .header("Sec-WebSocket-Version", 13)
    .header("X-Header-Foo", "bar")
    .header("X-Header-Abc", "DEF")
    .get();

// result.getStatus() == 101
// result.getHeaders().getFirst("X-Header-Foo") == "bar"
// result.getHeaders().getFirst("X-Header-Abc") == "DEF"
// result.getHeaders().getFirst("a") == "b"
```

## Related Pages

- [Accept Protocol](pages/AcceptProtocol.md)
- [Reject With HTTP](pages/RejectWithHttp.md)
- [Home](../README.md)

