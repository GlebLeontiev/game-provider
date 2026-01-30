# Game Provider — Platform Integration POC

## Architecture

### Authentication Flow 

1. Player visits Casino, logs in, selects a game
2. Platform authenticates the Player
3. Platform issues a signed **JWT token** containing: `playerId`, `platformId`, `gameId`
4. Platform redirects the Player to Game Provider with the token
5. Game Provider **validates** the token (signature + expiration)
6. Game Provider checks **platform-game permissions**
7. Access granted or denied based on validation results

### How the Authorization between multiple Platforms and our Game Provider is handled

**Architecture:**
- Each Gaming Platform has their own RSA key pair
- Platform keeps private key secret (to sign tokens)
- Game Provider stores each platform's public key in a registry (PlatformRegistry.java)
- Token validation: Extract `platformId` → Look up public key → Verify signature



## Use Cases

### Use Case 1: Authenticated Player Login Flow
- Player authenticates with the Platform
- Platform issues JWT → redirects to Game Provider
- Game Provider validates token → grants access
- **Result: 200 OK** with session details

### Use Case 2: Non-Authenticated Access Denied
- No token / invalid token / expired token
- Game Provider rejects at the filter level
- **Result: 401 Unauthorized**

### Use Case 3: Game Not Allowed for Platform
- Valid token, but the game is not in the platform's allowed list
- E.g., Platform-A tries to serve Poker (only Slots + Roulette allowed)
- **Result: 403 Forbidden**


### Token Claims Explained

| Claim | Example Value | Purpose |
|-------|---------------|---------|
| `platformId` | `"platform-a"` | Used to look up the correct public key for signature validation. Without this, we wouldn't know which platform's key to use. |
| `gameId` | `"slot-game-1"` | Ensures token was issued for THIS specific game. Prevents token reuse across different games (e.g., token for slots cannot be used for poker). |

## Platform-Game Permissions Matrix

| Platform Id | Allowed Games Id        |
|-------------|-------------------------|
| platform-a  | slot-game-1, roulette-1 |
| platform-b  | slot-game-1, poker-1    |
| platform-c  | roulette-1              |

### API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/game/{gameId}/launch` | Launch a game (requires valid JWT) |
| GET | `/api/token-simulator/generate` | Generate a test JWT token (POC helper) |
| GET | `/api/token-simulator/generate-expired` | Generate an expired JWT (POC helper) |
| GET | `/api/token-simulator/platforms` | List all registered platforms (POC helper) |
| GET | `/q/swagger-ui` | Swagger UI |

The server starts on `http://localhost:8888`.
