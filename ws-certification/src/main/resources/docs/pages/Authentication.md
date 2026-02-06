# Authentication

## Overview

The WS Certification Extension uses a custom authentication scheme called "test" to verify request credentials.

## Authentication Scheme

| Property | Value |
|----------|-------|
| **Scheme Name** | test |
| **Authenticator Class** | WsCertificationRequestAuthenticator |
| **Account Lookup** | By email address |

## How It Works

1. The extension receives a WebSocket connection request
2. The `WsCertificationRequestAuthenticator` extracts the authentication credentials
3. The authenticator uses the `AccountProvider` to look up the account by email
4. If the account is found, the request is authenticated

## Related Pages

- [Extension Configuration](pages/ExtensionConfiguration.md)
- [Authentication Request](pages/AuthenticationRequest.md)
- [Home](../README.md)

