# Client Close With Reason

## Overview

Tests client-initiated WebSocket close with a reason phrase.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/clientCloseWithReason` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionClosed` | Echoes close code and reason |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/clientCloseWithReason");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    session.close(new CloseReason(() -> 4444, "client close test"));
    // Connection closed with code 4444, reason "client close test"
}
```

## Related Pages

- [Client Close Without Reason](pages/ClientCloseWithoutReason.md)
- [Server Close With Reason](pages/ServerCloseWithReason.md)
- [Home](../README.md)

