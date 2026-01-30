# Multiplayer Poker Game (Texas Hold'em Simplified)

A complete multi-module Maven project implementing a text-based multiplayer poker game using Java 21.

## Project Structure

The project consists of 4 Maven modules:

1. **poker-common**: Shared utilities, constants, and protocol helpers
2. **poker-model**: Business logic, game state, entities, and design patterns
3. **poker-server**: Server application with Virtual Threads and Observer pattern
4. **poker-client**: Console-based client application

## Features

- **Multi-module Maven Architecture**: Clean separation of concerns
- **Java 21**: Uses latest features including Virtual Threads
- **Design Patterns**: Strategy, State, Factory, Command, and Observer patterns
- **Fixed Limit Poker**: With Draw phase for card exchange
- **Server Authority**: Server holds master deck, validates all actions
- **Virtual Threads**: Efficient client connection handling
- **Protocol-based Communication**: String-based UTF-8 protocol
- **Comprehensive Testing**: JUnit 5 tests with 70% coverage requirement

## Building the Project

```bash
# Build all modules
mvn clean install

# Build Fat JARs
mvn clean package

# Run tests with coverage
mvn test jacoco:report
```

## Running the Server

```bash
# Default port (8888)
cd poker-server/target
java -jar poker-server-1.0.0.jar

# Custom port
java -jar poker-server-1.0.0.jar 9999
```

## Running the Client

```bash
# Connect to localhost:8888
cd poker-client/target
java -jar poker-client-1.0.0.jar

# Connect to custom host and port
java -jar poker-client-1.0.0.jar localhost 8888
```

## Game Flow

1. **LOBBY**: Wait for 2-4 players
2. **ANTE**: Collect forced bets
3. **DEAL**: Deal 5 cards to each player
4. **BET1**: First betting round
5. **DRAW**: Players can exchange up to 3 cards
6. **BET2**: Second betting round
7. **SHOWDOWN**: Compare hands
8. **PAYOUT**: Distribute pot
9. **END**: Game finished

## Client Commands

- `CREATE ANTE=<n> BET=<n>` - Create a new game
- `JOIN GAME=<id> NAME=<name>` - Join a game
- `START` - Start the game (host only)
- `BET AMOUNT=<n>` - Place a bet
- `CALL` - Call the current bet
- `CHECK` - Check (if no bet to call)
- `FOLD` - Fold your hand
- `DRAW CARDS=<i,j,k>` - Exchange cards (indices 0-4, max 3)
- `STATUS` - Request game status
- `QUIT` - Disconnect

## Protocol Format

### Client to Server
```
COMMAND [PARAM=value ...]
```

### Server to Client
```
GAME_ID PLAYER_ID EVENT [PARAM=value ...]
```

## Technical Stack

- **Java**: 21
- **Build Tool**: Maven 3.6+
- **Testing**: JUnit 5
- **Logging**: SLF4J with Logback
- **Code Generation**: Lombok
- **Packaging**: Maven Shade Plugin (Fat JARs)

## Design Patterns Implemented

1. **Strategy**: `HandEvaluator` interface with default implementation
2. **State**: `GamePhase` enum managing game state machine
3. **Factory**: `GameFactory` and `HandEvaluatorFactory`
4. **Command**: `GameCommand` for protocol parsing
5. **Observer**: `GameObserver` interface for event broadcasting

## Testing

The project includes comprehensive unit tests covering:
- Card and Deck operations
- Hand evaluation (all poker hand types)
- Player actions and betting
- Game state transitions
- Protocol parsing

Run tests with:
```bash
mvn test
```

View coverage report:
```bash
mvn jacoco:report
# Open target/site/jacoco/index.html
```

## License

This project is created for educational purposes.

