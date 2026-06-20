package mage.game;

import mage.players.Library;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

/**
 * A Library that shares its underlying card deque with one other DandanSharedLibrary.
 * Both players in a Dandan game draw from and return cards to the same physical deque.
 *
 * The emptyDraw flag remains per-instance so only the player who actually drew from
 * the empty library loses — not both players simultaneously.
 *
 * Note: game-state copies (for AI lookahead / undo) share the same deque reference,
 * so AI and rollback do not function correctly in this format.
 */
public class DandanSharedLibrary extends Library {

    private final UUID ownerId;

    public DandanSharedLibrary(UUID ownerId, Deque<UUID> sharedCards) {
        super(ownerId);
        this.ownerId = ownerId;
        this.library = sharedCards;
    }

    private DandanSharedLibrary(DandanSharedLibrary other) {
        super(other.ownerId);
        this.ownerId = other.ownerId;
        this.library = other.library; // intentionally share the same deque
        this.emptyDraw = other.emptyDraw;
    }

    /** Returns a view that shares the same underlying deque (for game-state copy). */
    @Override
    public Library copy() {
        return new DandanSharedLibrary(this);
    }

    public static Deque<UUID> createSharedDeck() {
        return new ArrayDeque<>();
    }
}
