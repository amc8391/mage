# Dandan Format — Implementation TODO

See `DANDAN_RESEARCH.md` for format rules and architecture findings.

---

## Phase 1 — Deck Validator ✅

- [x] Create `Mage.Server.Plugins/Mage.Deck.Constructed/src/mage/deck/Dandan.java`
  - Extends `DeckValidator` directly (not `Constructed` — no set/rarity system needed)
  - Enforces: exactly 80 cards, no sideboard, allowed card types, copy limits, min 20 Islands
- [x] Register in `Mage.Server/config/config.xml` under `<deckTypes>` as `"Variant Magic - Dandan"`

---

## Phase 2 — Game Type Plugin ✅

- [x] Created `Mage.Server.Plugins/Mage.Game.DandanDuel/` plugin
  - `DandanSharedLibrary` — subclass of `Library` where two instances share a single `Deque<UUID>`
  - `DandanDuel` — extends `TwoPlayerDuel`, overrides `init()` to call `setupSharedLibrary()`
    which snapshots p1's shuffled library into a shared deque and assigns views to both players
  - `DandanDuelType`, `DandanMatch` — standard game-type wiring
- [x] Added `Mage.Game.DandanDuel` to `Mage.Server.Plugins/pom.xml`
- [x] Registered as `"Dandan Duel"` in `Mage.Server/config/config.xml`
- [x] Core changes (minimal): `Library.library` and `Library.emptyDraw` made `protected`;
  `Library.getPlayerId()` and `PlayerImpl.setLibrary()` added

**Known limitations (Phase 2):**
- AI lookahead and undo (game-state rollback) are not supported — copied game states share
  the same `Deque` reference instead of getting an independent deep copy
- Player 2's submitted deck cards are loaded but only p1's 80 cards form the shared library;
  both decks must pass the Dandan validator

---

## Phase 3 — Shared Graveyard (hard, ~3–5 days)

This is the most invasive change. The graveyard is per-player and threaded through zone-change events and targeting.

- [ ] Research options for sharing the graveyard:
  - **Option A (proxy):** Override graveyard accessor on both `Player` objects to return a single shared `Graveyard` instance. Audit all callers for ownership assumptions.
  - **Option B (new zone):** Add a `SHARED_GRAVEYARD` variant to the `Zone` enum and teach `ZonesHandler`, `GameImpl`, and targeting filters about it. More correct but larger diff.
- [ ] Whichever approach: update `ZonesHandler.moveToGraveyard()` to route to the shared zone
- [ ] Update targeting filters that distinguish "your graveyard" vs "opponent's graveyard":
  - `TargetCardInYourGraveyard`
  - `TargetCardInOpponentsGraveyard`
  - `TargetCardInASingleGraveyard`
  - Any `FilterCard` predicates checking graveyard ownership
- [ ] Verify `GameState` hash/copy logic handles the shared graveyard without duplication

---

## Phase 4 — Testing & Edge Cases (~1 week)

- [ ] Memory Lapse returning spell to "top of library" works correctly on the shared library
- [ ] Dandân's "can't attack if defending player controls no Islands" triggers correctly (card is already implemented — just verify)
- [ ] Mill effects route to the shared library/graveyard correctly
- [ ] Draw-loss fires for the correct player when shared library empties mid-turn
- [ ] Mulligan: confirm the one free mulligan option works (existing `ParisMulligan` or `LondonMulligan` setting)
- [ ] AI players can participate (or at minimum don't crash)
- [ ] Write integration tests in `Mage.Tests` covering the above scenarios
