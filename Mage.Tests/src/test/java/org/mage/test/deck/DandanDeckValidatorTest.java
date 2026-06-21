package org.mage.test.deck;

import mage.deck.Dandan;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.MageTestPlayerBase;

/**
 * Unit tests for the Dandân format deck validator.
 */
public class DandanDeckValidatorTest extends MageTestPlayerBase {

    @Test
    public void testGetDeckMinSize_returns80() {
        Dandan validator = new Dandan();
        Assert.assertEquals(80, validator.getDeckMinSize());
    }

    @Test
    public void testGetSideboardMinSize_returns0() {
        Dandan validator = new Dandan();
        Assert.assertEquals(0, validator.getSideboardMinSize());
    }

    @Test
    public void testValidatorName() {
        Dandan validator = new Dandan();
        Assert.assertEquals("Variant Magic - Dandan", validator.getName());
    }

    @Test
    public void testValidate_emptyDeck_returnsFalse() {
        Dandan validator = new Dandan();
        mage.cards.decks.Deck emptyDeck = new mage.cards.decks.Deck();
        boolean result = validator.validate(emptyDeck);
        Assert.assertFalse("Empty deck should fail validation", result);
    }

    @Test
    public void testValidate_emptyDeck_hasDeckSizeError() {
        Dandan validator = new Dandan();
        mage.cards.decks.Deck emptyDeck = new mage.cards.decks.Deck();
        validator.validate(emptyDeck);
        Assert.assertFalse("Should have errors for empty deck", validator.getErrorsList().isEmpty());
    }
}
