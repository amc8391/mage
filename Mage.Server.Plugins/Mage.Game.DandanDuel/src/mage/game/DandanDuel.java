package mage.game;

import mage.constants.MultiplayerAttackOption;
import mage.constants.RangeOfInfluence;
import mage.game.match.MatchType;
import mage.game.mulligan.Mulligan;
import mage.players.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.UUID;

/**
 * Dandân (Forgetful Fish) game mode.
 *
 * Both players draw from and discard to the same shared 80-card library and graveyard.
 * The game otherwise follows standard two-player duel rules.
 *
 * Shared library: backed by a single Deque<UUID> in DandanSharedLibrary. emptyDraw is
 * tracked per-player so only the player who draws from an empty library loses.
 *
 * Shared graveyard: both players' getGraveyard() returns the same Graveyard instance.
 * All cards in the shared library are owned by p1, so ownership-based routing in
 * putInGraveyard() always resolves to p1's (shared) graveyard.
 *
 * Known limitation: AI lookahead and undo are not supported — game-state copies share
 * the deque reference and graveyard reference rather than deep-copying them.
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
        super.init(choosingPlayerId);
        setupSharedZones();
    }

    /**
     * After normal init, replace both players' individual libraries and graveyards
     * with shared instances.
     *
     * Library: p1's already-shuffled 80-card library becomes the authoritative shared deck.
     * Graveyard: a single Graveyard object is assigned to both players. Since all cards
     * are owned by p1, putInGraveyard() naturally routes everything to p1's graveyard,
     * which is the shared instance.
     */
    private void setupSharedZones() {
        Iterator<Player> it = state.getPlayers().values().iterator();
        if (!it.hasNext()) return;
        Player p1 = it.next();
        if (!it.hasNext()) return;
        Player p2 = it.next();

        // Shared library
        Deque<UUID> sharedDeck = new ArrayDeque<>(p1.getLibrary().getCardList());
        p1.setLibrary(new DandanSharedLibrary(p1.getId(), sharedDeck));
        p2.setLibrary(new DandanSharedLibrary(p1.getId(), sharedDeck));

        // Shared graveyard — one instance, both players point to it
        Graveyard sharedGraveyard = new Graveyard();
        p1.setGraveyard(sharedGraveyard);
        p2.setGraveyard(sharedGraveyard);

        informPlayers("Both players share one " + sharedDeck.size()
                + "-card Dandan library and one graveyard.");
    }

    @Override
    public DandanDuel copy() {
        return new DandanDuel(this);
    }
}
