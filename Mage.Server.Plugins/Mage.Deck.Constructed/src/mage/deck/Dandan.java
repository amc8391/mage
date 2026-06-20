package mage.deck;

import mage.cards.Card;
import mage.cards.decks.Deck;
import mage.cards.decks.DeckValidator;
import mage.cards.decks.DeckValidatorErrorType;
import mage.constants.SubType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Dandân (Forgetful Fish) format.
 *
 * Both players share a single 80-card deck and graveyard (enforced at the game level,
 * not here). This validator checks only deck composition:
 *   - Exactly 80 cards, no sideboard
 *   - Only Dandan, Memory Lapse, Islands, and non-creature instants/sorceries
 *   - Max 10 Dandan, max 8 Memory Lapse, min 20 Islands
 *   - All other spells: standard 4-copy limit
 */
public class Dandan extends DeckValidator {

    private static final int DECK_SIZE = 80;
    private static final int MAX_DANDAN = 10;
    private static final int MAX_MEMORY_LAPSE = 8;
    private static final int MIN_ISLANDS = 20;
    private static final int MAX_OTHER_COPIES = 4;

    public Dandan() {
        super("Variant Magic - Dandan", "Dandan");
    }

    @Override
    public int getDeckMinSize() {
        return DECK_SIZE;
    }

    @Override
    public int getSideboardMinSize() {
        return 0;
    }

    @Override
    public boolean validate(Deck deck) {
        boolean valid = true;
        errorsList.clear();

        Collection<Card> cards = deck.getMaindeckCards();

        if (cards.size() != DECK_SIZE) {
            addError(DeckValidatorErrorType.DECK_SIZE, "Deck",
                    "Must contain exactly " + DECK_SIZE + " cards: has " + cards.size() + " cards");
            valid = false;
        }

        if (!deck.getSideboard().isEmpty()) {
            addError(DeckValidatorErrorType.DECK_SIZE, "Sideboard",
                    "Must be empty: has " + deck.getSideboard().size() + " cards");
            valid = false;
        }

        Map<String, Integer> counts = new HashMap<>();
        countCards(counts, cards);

        for (Card card : cards) {
            if (!isLegalCard(card) && !errorsListContainsGroup(card.getName())) {
                addError(DeckValidatorErrorType.WRONG_SET, card.getName(),
                        "Not legal in Dandan: only Dandan, Memory Lapse, Islands, and non-creature instants/sorceries allowed",
                        true);
                valid = false;
            }
        }

        int dandanCount = counts.getOrDefault("Dandan", 0);
        if (dandanCount > MAX_DANDAN) {
            addError(DeckValidatorErrorType.OTHER, "Dandan",
                    "Too many copies: " + dandanCount + " (max " + MAX_DANDAN + ")", true);
            valid = false;
        }

        int memoryLapseCount = counts.getOrDefault("Memory Lapse", 0);
        if (memoryLapseCount > MAX_MEMORY_LAPSE) {
            addError(DeckValidatorErrorType.OTHER, "Memory Lapse",
                    "Too many copies: " + memoryLapseCount + " (max " + MAX_MEMORY_LAPSE + ")", true);
            valid = false;
        }

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String name = entry.getKey();
            int count = entry.getValue();
            if (name.equals("Dandan") || name.equals("Memory Lapse") || name.equals("Island")) {
                continue;
            }
            if (count > MAX_OTHER_COPIES) {
                addError(DeckValidatorErrorType.OTHER, name, "Too many: " + count, true);
                valid = false;
            }
        }

        int islandCount = counts.getOrDefault("Island", 0);
        if (islandCount < MIN_ISLANDS) {
            addError(DeckValidatorErrorType.OTHER, "Island",
                    "Must contain at least " + MIN_ISLANDS + " Islands: has " + islandCount);
            valid = false;
        }

        return valid;
    }

    private boolean isLegalCard(Card card) {
        if ("Dandan".equals(card.getName())) {
            return true;
        }
        if (card.isLand() && card.hasSubtype(SubType.ISLAND, null)) {
            return true;
        }
        return (card.isInstant() || card.isSorcery()) && !card.isCreature();
    }
}
