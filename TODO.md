# Dandan Format — Implementation TODO

See `DANDAN_RESEARCH.md` for format rules and architecture findings.

---

## Phase 1 — Deck Validator (easy, ~2 hrs)

- [ ] Create `Mage.Server.Plugins/Mage.Deck.Constructed/src/mage/deck/Dandan.java`
  - Extend `Constructed` with name `"Constructed - Dandan"`
  - Override `validate()` to enforce:
    - Exactly 80 cards total
    - Only Dandân, Memory Lapse, Islands, and non-creature instants/sorceries allowed
    - Max 10 Dandân (only creature permitted)
    - Max 8 Memory Lapse
    - Minimum 20 Islands
  - `getDeckMinSize()` → 80, `getSideboardMinSize()` → 0
- [ ] Register in `Mage.Server/config/config.xml` under `<deckTypes>`:
  ```xml
  <deckType name="Constructed - Dandan" jar="plugins/mage-deck-constructed.jar" className="mage.deck.Dandan"/>
  ```

---

## Phase 2 — Game Type Plugin (medium, ~1–2 days)

- [ ] Create new plugin directory: `Mage.Server.Plugins/Mage.Game.DandanDuel/`
  - Copy structure from `Mage.Server.Plugins/Mage.Game.TwoPlayerDuel/` as a starting point
  - Add `pom.xml` referencing parent and core `mage` dependency
- [ ] Create `mage.game.DandanDuel` extending `GameImpl` (or `TwoPlayerDuel`)
  - Override `loadCards()` / `init()` to:
    - Build the shared 80-card library once
    - Assign the same `Library` object to both players (or proxy calls to a single shared instance)
  - Override draw-loss condition: when shared library is empty and a player must draw, that player loses
- [ ] Create `DandanDuelType` and `DandanMatch` (mirror `TwoPlayerDuelType` / `TwoPlayerMatch`)
- [ ] Register plugin in `Mage.Server/config/config.xml` under `<gameTypes>`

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
