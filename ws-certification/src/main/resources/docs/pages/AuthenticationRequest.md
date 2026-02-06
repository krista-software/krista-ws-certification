# Authentication Request

## Overview

Tests authentication verification by returning the authenticated account name.

## Request Details

| Property | Value |
|----------|-------|
| **Path Element** | `/authentication` |
| **Protocol** | WebSocket (WsProtocol) |
| **Authentication** | Required (scheme: "test") |

## WebSocket Events Handled

| Event | Description |
|-------|-------------|
| `WsConnectionOpened` | Returns authenticated account name |

## Usage Example

```java
WebSocketContainer container = ContainerProvider.getWebSocketContainer();
URI uri = URI.create("ws://localhost:8765/extension/api/{routingId}/authentication");
try (Session session = container.connectToServer(MessageHandler.class, uri)) {
    Thread.sleep(100);
    // Receives: account name (e.g., "tarun")
}
```

## Authentication Flow

1. Client connects to `/authentication` endpoint
2. Server authenticates using "test" scheme
3. `WsCertificationRequestAuthenticator` looks up account by email
4. On success, account name is sent as text message
5. Connection closes normally

## Related Pages

- [Authentication](pages/Authentication.md)
- [Extension Configuration](pages/ExtensionConfiguration.md)
- [Home](../README.md)

