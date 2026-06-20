# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

XMage is a Magic: The Gathering card game engine written in Java. It's a comprehensive game implementation that includes:
- A game simulation engine supporting 28,000+ unique cards and 73,000+ reprints
- Multiple game modes (duel, multiplayer, Commander, draft, sealed, etc.)
- A client-server architecture with desktop UI and AI opponents
- Extensive ability system for card mechanics implementation
- Tournament management system

## Build & Development Commands

### Maven Build
The project uses Maven for building. Key commands:

```bash
# Clean build (Maven)
make clean
mvn clean

# Build all modules (skips tests for speed)
make build
mvn install package -DskipTests

# Run all tests
mvn test

# Run tests with code coverage (generates reports in Mage.Reports/target/site/jacoco-aggregate/)
mvn install -Djacoco.skip=false -Dmaven.test.failure.ignore=true

# Run specific test
mvn test -Dtest=TestClassName

# Package client and server distributions
make package

# Full build with packaging
make install
```

### Java Version
- Target: Java 8 (must run under JRE 8+)
- Build: OpenJDK 17 (for CI)
- Configured in pom.xml: `<java.version>1.8</java.version>`

### Code Coverage
- Uses JaCoCo for code coverage collection
- Default: disabled (set `jacoco.skip=true` in root pom.xml)
- Reports can be generated and uploaded to SonarCloud
- Coverage data: `Mage.Reports/target/site/jacoco-aggregate/`

## Architecture Overview

### Multi-Module Maven Project

**Core Modules:**
- **Mage** (388,500+ LOC): Core game engine
  - `mage.game`: Game state, players, turns, phases
  - `mage.cards`: Card definitions, deck management
  - `mage.abilities`: Ability system (triggered, activated, static)
  - `mage.game.permanent`: Battlefield management
  - `mage.game.stack`: Spell/ability resolution
  - `mage.filter`: Card/permanent filtering system
  - `mage.constants`: Enums for zones, colors, supertypes, etc.

- **Mage.Common**: Shared interfaces and view classes between client/server
  - `mage.interfaces.MageServer`, `MageClient`: RPC interfaces
  - `mage.view.*`: Serializable view objects for client display (CardView, GameView, etc.)
  - `mage.cards.MageCard*`: Card rendering contracts
  - JBoss Remoting for client-server communication

- **Mage.Sets** (1000+ set implementations): Magic card set definitions
  - Each set is a Java class inheriting from ExpansionSet
  - 28,000+ individual card implementations

- **Mage.Server**: Game server
  - `mage.server.Main`: Server entry point
  - `mage.server.MageServerImpl`: Server implementation
  - `mage.server.managers`: Game/table/user/match management
  - Configuration via `config/config.xml` (server address, port 17171, max games, etc.)

- **Mage.Client**: Desktop GUI client (Swing-based)
  - `mage.client.game`: Game UI components
  - `mage.client.deckeditor`: Deck editor UI
  - `mage.client.cards`: Card display and rendering
  - Swing + SwingLabs for graphics

- **Mage.Server.Plugins**: Game modes, AI, tournament formats, deck formats
  - Game implementations: TwoPlayerDuel, CommanderDuel, etc.
  - AI players: Human, AIMCTS, AIMinimax, DraftBot
  - Tournament types: BoosterDraft, Sealed, Constructed
  - Deck formats: Constructed, Limited

- **Mage.Tests**: Integration test suite (1,990+ test files)
- **Mage.Verify**: Card data verification utilities

### Core Game Engine Architecture

**Game Execution Flow:**
1. `Game` (interface) / `GameImpl` (4,270 LOC): Central game state management
   - Manages players, battlefield, zones, stack, turn order
   - Resolves spells and abilities
   - Enforces rules and interactions

2. **Zone System:**
   - Battlefield (permanents), Hand, Library, Graveyard, Stack, Exile, etc.
   - Handled by `GameImpl` and `ZonesHandler` (542 LOC)

3. **Card Model:**
   - `Card` (interface): Base card representation
   - `Permanent`: Cards on the battlefield
   - Cards have abilities, types, costs, counters

4. **Ability System:**
   - `Ability` (interface): Base ability contract
   - `ActivatedAbility`: Player-triggered abilities
   - `TriggeredAbility`: Automatic abilities (on events)
   - `StaticAbility`: Continuous effects
   - `Abilities` collection in cards/permanents

5. **Effects & Resolution:**
   - `Effect` (interface): Ability effects
   - `ContinuousEffect`: Effects that persist and modify game state
   - `ContinuousEffects`: Manages effect layers and interactions
   - Supports complex interactions (copy, replacement, etc.)

6. **Game State Management:**
   - `GameState` (1,758 LOC): Immutable snapshot of game state
   - `GameImpl` applies changes and maintains history
   - Turn structure via `Turn`, `Phase`, `Step` classes

**Card Definition Pattern:**
Each card in Mage.Sets extends `CardImpl` or uses helper classes:
- Abilities added via constructors
- Effects added to abilities
- Example: `Ability ability = new SimpleActivatedAbility(...)`

**Plugin System:**
- Game modes, AI, tournaments loaded at runtime via JSPF (Java Simple Plugin Framework)
- Located in `Mage.Server.Plugins` subdirectories
- Allows extensibility without modifying core server

### Data Flow: Client-Server Communication

1. **Client** connects via JBoss Remoting to **Server** (port 17171)
2. **Server** implements `MageServer` interface (RPC methods)
3. **Client** implements `MageClient` interface for callbacks
4. Communication uses serialized view objects (CardView, GameView, etc.) from Mage.Common
5. Game state stays on server; client displays views

### Testing Patterns

**Unit Tests:**
- Framework: JUnit 5 (with JUnit 4 compatibility via vintage-engine)
- Assertions: AssertJ
- Location: `*/src/test/java/`
- Maven Surefire configures test output with tree reporter

**Game Tests (Mage.Tests):**
- Integration tests for card abilities and complex interactions
- Test data in `Mage.Tests/src/test/data/`
- Uses `TestPlayer`, `TestGame` helpers for setup

**Verify Tests (Mage.Verify):**
- Card data validation (rarity, types, costs)
- File: `src/test/java/mage/verify/VerifyCardDataTest.java`

## Important File Locations

- **Root POM**: `/pom.xml` - Version (1.4.58), module declarations, dependency management
- **Server Config**: `/Mage.Server/config/config.xml` - Server address, ports, game limits
- **Test Config**: `/Mage.Tests/config/config.xml`
- **CI Config**: `/.travis.yml` - Travis CI build configuration (OpenJDK 17, test command)
- **Card Data**: `/Utils/mtg-cards-data.txt`, `/Utils/known-sets.txt` - Card metadata for generation

## Development Patterns & Conventions

### Card Implementation
1. One Java class per card (or per face for double-faced cards)
2. Extend `CardImpl` or use standard patterns
3. Add abilities in constructor
4. Use `addAbility()` for static/triggered abilities
5. Use `addActivatedAbility()` for activated abilities
6. Reference constants from `mage.constants.*` packages

### Ability Implementation
- Triggered abilities extend `TriggeredAbilityImpl`
- Activated abilities extend `ActivatedAbilityImpl`
- Effects added via ability.addEffect()
- Conditions and costs are configurable

### Constants & Enums
Critical enum packages (used extensively):
- `mage.constants.Zone`: Card zones (Library, Hand, Battlefield, etc.)
- `mage.constants.CardType`: Card types (Creature, Sorcery, etc.)
- `mage.constants.Color`: Mana colors (White, Blue, Black, Red, Green)
- `mage.constants.SubType`: Card subtypes
- `mage.constants.Rarity`: Card rarity

### Filtering System
- `Filter` and predicate-based card/permanent filtering
- `FilterCard`, `FilterPermanent`: Pre-built filter implementations
- `FilterPredicate`: Custom filtering logic

## Known Issues & Constraints

1. **Dependencies:**
   - SwingX (1.6.1) and Swing-based GUI are legacy/unmaintained
   - H2 database pinned to 1.4.197 (see pom.xml comment on v2 compatibility issues)

2. **Card Data:**
   - 28,000 unique cards require extensive manual implementation
   - Reprints tracked separately (73,000+ total)
   - Card generation tools in `/Utils/` directory

3. **Java 8 Requirement:**
   - Game must run under Java 8; impacts available libraries and syntax

## Proto Buffers
- Single `.proto` file: `Mage/src/main/proto/result.proto`
- Compiled to Java via Maven (protoc-jar-maven-plugin)
- Output in `Mage/target/generated-sources`

