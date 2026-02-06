# Server Ping Pong Manual

## Overview

Tests server-initiated ping frames with manual pong handling.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/serverPingPongManual` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Not required |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionOpened` | Server sends ping with "manual ping!" payload |
| `WsPongReceived` | Client pong received - echoed as binary |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/serverPingPongManual");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    Thread.sleep(2000);
    // Receives: binary message "manual ping!"
}
```

## Related Pages

- [Client Ping Pong Auto](pages/ClientPingPongAuto.md)
- [Client Ping Pong Manual](pages/ClientPingPongManual.md)
- [Home](../README.md)

