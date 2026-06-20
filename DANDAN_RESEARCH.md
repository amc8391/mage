# Dandan Format — Research Notes

## Format Overview

Dandân (also called "Forgetful Fish") is a casual constructed format created by Nick Floyd (~1996–1997), popularized by the Rhystic Studies YouTube channel in 2023.

**Key twist:** Both players share a single 80-card deck **and** a single graveyard for the entire game.

## Rules

- Each player starts at 20 life, draws 7 cards (from the shared deck)
- One free mulligan allowed
- Win by reducing opponent to 0 life, or when the shared library empties and your opponent must draw
- All other standard Magic rules apply
- No official ban list (unsanctioned casual format)

## Deck Composition (fixed)

| Card | Copies | Notes |
|---|---|---|
| Dandân | 10 | Only creature allowed |
| Memory Lapse | 8 | Only card with a copy limit otherwise |
| Island | ≥20 | Basic land |
| Instants / Sorceries | remainder | Non-creature spells only |

Total: **80 cards**

Dandân itself: 2/1 blue Fish for UU, can't attack if defending player controls no Islands. (Arabian Nights, set code `AN`.)

## Cards Already Implemented in XMage

- `Mage.Sets/src/mage/cards/d/Dandan.java` ✓
- `Mage.Sets/src/mage/cards/m/MemoryLapse.java` ✓

No card implementation work needed.

---

## XMage Architecture Findings

### Deck Format System

- Base class: `Mage/src/main/java/mage/cards/decks/DeckValidator.java`
- Standard constructed base: `Mage/src/main/java/mage/cards/decks/Constructed.java`
- All 52 format implementations: `Mage.Server.Plugins/Mage.Deck.Constructed/src/mage/deck/`
- Registration: entries in `Mage.Server/config/config.xml` → `<deckTypes>`
- Factory: `DeckValidatorFactory` (singleton) loads via reflection at server startup

A minimal format is ~20–50 lines (just extend `Constructed`, set `setCodes` or override `validate()`). The deck validator for Dandan is trivial.

### Game Type System

- All game plugins live in `Mage.Server.Plugins/Mage.Game.*/`
- Simplest: `Mage.Game.TwoPlayerDuel/` — 3 files, 112 LOC total
- Game type registered in `config.xml` under `<gameTypes>`
- `GameImpl` (4,270 LOC) is the engine core in `Mage/src/main/java/mage/game/GameImpl.java`

### The Shared Library Problem

Library is owned per-player: `PlayerImpl.drawCards()` calls `getLibrary().drawFromTop(game)`.

Relevant code path:
```
PlayerImpl.drawCards()
  → getLibrary().drawFromTop(game)   // per-player Library object
  → card.moveToZone(Zone.HAND, ...)
```

The library object is stored directly on each `Player`. There is no engine concept of a shared zone between players.

**Least-invasive approach:** In the Dandan game init, build one `Library` object and assign it to both players. Override the draw-loss condition to check the shared library's size.

### The Shared Graveyard Problem

Graveyard is also per-player, referenced in:
- `ZonesHandler.java` (zone-change routing)
- `GameState.java` (state hashing, serialization)
- Targeting filters:
  - `TargetCardInYourGraveyard`
  - `TargetCardInOpponentsGraveyard`
  - `TargetCardInASingleGraveyard`

This is the hardest part of the implementation. Two options:

**Option A — Proxy (less invasive):** Override graveyard accessors on both `Player` objects to return the same `Graveyard` instance. Risk: ownership-sensitive code may misbehave (e.g. targeting filters that distinguish "your" vs "opponent's" graveyard — irrelevant in Dandan's fixed card pool but may cause crashes).

**Option B — New Zone (more correct):** Add a zone variant to the `Zone` enum and teach `ZonesHandler` / `GameImpl` about it. Larger diff but cleaner long-term.

Given Dandan's fixed card pool (no graveyard-targeting spells in the deck), Option A is likely sufficient in practice.

### Memory Lapse on a Shared Library

Memory Lapse counters a spell and puts it on top of its owner's library. On a shared library this is unambiguous — there is only one library. Worth a specific test case since the "owner's library" wording could hit ownership logic.

---

## Effort Summary

| Phase | Task | Estimate |
|---|---|---|
| 1 | Deck validator | ~2 hrs |
| 2 | Game type plugin + shared library | ~1–2 days |
| 3 | Shared graveyard | ~3–5 days |
| 4 | Testing & edge cases | ~1 week |
| **Total** | | **~2–3 weeks** |

The deck validator alone is trivial. The shared library/graveyard is a fundamental engine assumption that Dandan breaks — that's where nearly all the effort lives.
