package mage.game;

import mage.constants.MultiplayerAttackOption;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.game.match.MatchType;
import mage.game.mulligan.Mulligan;
import mage.game.turn.TurnMod;
import mage.players.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.UUID;

/**
 * Dandân (Forgetful Fish) game mode.
 *
 * Both players draw from and discard to the same shared 80-card library.
 * The game otherwise follows standard two-player duel rules.
 *
 * Implementation note: the shared library is backed by a single Deque<UUID>
 * instance assigned to both players via DandanSharedLibrary. The emptyDraw
 * flag is tracked per-player so only the player who draws from an empty
 * library loses. AI lookahead and undo are not supported (they share the
 * same deque reference across game-state copies).
 */
public class DandanDuel extends TwoPlayerDuel {

    public DandanDuel(MultiplayerAttackOption attackOption, RangeOfInfluence range, Mulligan mulligan,
                      int minimumDeckSize, int startLife, int startHandSize) {
        super(attackOption, range, mulligan, minimumDeckSize, startLife, startHandSize);
    }

    public DandanDuel(final DandanDuel game) {
        super(game);
    }

    @Override
    public MatchType getGameType() {
        return new DandanDuelType();
    }

    @Override
    protected void init(UUID choosingPlayerId) {
        // TwoPlayerDuel.init() → GameImpl.init(): loads cards, shuffles each player's library,
        // deals opening hands, and adds the first-player skip-draw turn mod.
        super.init(choosingPlayerId);
        setupSharedLibrary();
    }

    /**
     * After normal init, replace both players' individual libraries with two views
     * into a single shared Deque. Player 1's already-shuffled 80-card library
     * becomes the authoritative shared deck; player 2's submitted cards are not used
     * (the deck validator ensures both decks are valid Dandan decks).
     */
    private void setupSharedLibrary() {
        Iterator<Player> it = state.getPlayers().values().iterator();
        if (!it.hasNext()) return;
        Player p1 = it.next();
        if (!it.hasNext()) return;
        Player p2 = it.next();

        // Snapshot p1's shuffled library into the shared deque
        Deque<UUID> sharedDeck = new ArrayDeque<>(p1.getLibrary().getCardList());

        // Both players get a view into the same deque.
        // All cards are owned by p1, so Library's ownership-based putOnTop/putOnBottom
        // delegation resolves correctly to p1's shared library.
        p1.setLibrary(new DandanSharedLibrary(p1.getId(), sharedDeck));
        p2.setLibrary(new DandanSharedLibrary(p1.getId(), sharedDeck));

        informPlayers("Both players share one " + sharedDeck.size() + "-card Dandan library.");
    }

    @Override
    public DandanDuel copy() {
        return new DandanDuel(this);
    }
}
