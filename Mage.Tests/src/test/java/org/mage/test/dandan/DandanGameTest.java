package org.mage.test.dandan;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestDandanBase;

/**
 * Integration tests for the Dandân (Forgetful Fish) game format.
 *
 * Shared library: both players draw from p1's single 80-card deck.
 * Shared graveyard: both players' getGraveyard() returns the same object.
 * All cards are owned by p1, so graveyard routing is automatic.
 */
public class DandanGameTest extends CardTestDandanBase {

    /**
     * Dandân can't attack if the defending player controls no Islands.
     * The attack command fails with an error when the restriction prevents it.
     */
    @Test
    public void testDandanCantAttackDefenderWithNoIslands() {
        addCard(Zone.BATTLEFIELD, playerA, "Island", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Dandan", 1);
        // playerB controls no Islands

        attack(3, playerA, "Dandan", playerB);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        try {
            execute();
            Assert.fail("Expected execute() to fail because Dandan can't attack a defender with no Islands");
        } catch (AssertionError e) {
            Assert.assertTrue("Expected 'Can't find available command - attack:Dandan' but got: " + e.getMessage(),
                    e.getMessage().contains("attack:Dandan"));
        }
    }

    /**
     * Dandân CAN attack when the defending player controls an Island.
     * playerB has an Island → attack is legal → playerB takes 4 damage (Dandân is 4/1).
     */
    @Test
    public void testDandanCanAttackDefenderWithIsland() {
        addCard(Zone.BATTLEFIELD, playerA, "Island", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Dandan", 1);
        addCard(Zone.BATTLEFIELD, playerB, "Island", 1);

        attack(3, playerA, "Dandan");

        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerA, 20);
        assertLife(playerB, 16); // Dandan is 4/1, hit playerB for 4
    }

    /**
     * Dandân sacrifices itself when its controller loses all Islands.
     */
    @Test
    public void testDandanSacrificesWhenControllerHasNoIslands() {
        // playerA has Dandan but NO Islands → self-sacrifice trigger fires at end of turn (SBA)
        addCard(Zone.BATTLEFIELD, playerA, "Dandan", 1);

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        // Dandan went to graveyard via self-sacrifice
        assertGraveyardCount(playerA, "Dandan", 1);
        assertPermanentCount(playerA, "Dandan", 0);
    }

    /**
     * Both players see cards in the shared graveyard.
     * Since all cards are owned by playerA (p1), they go to p1's graveyard.
     * After setupSharedZones(), p2.getGraveyard() == p1.getGraveyard().
     */
    @Test
    public void testSharedGraveyard_bothPlayersSeeSameGraveyard() {
        // playerA has Island (to keep Dandan alive) and Dandan; playerB has Lightning Bolt
        addCard(Zone.BATTLEFIELD, playerA, "Island", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Dandan", 1);
        addCard(Zone.BATTLEFIELD, playerB, "Mountain", 1);
        addCard(Zone.HAND, playerB, "Lightning Bolt", 1);

        // Turn 2: playerB uses Lightning Bolt to kill Dandan (1 toughness)
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Lightning Bolt", "Dandan");

        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        // Dandan is in the shared graveyard — both players should see it
        assertGraveyardCount(playerA, "Dandan", 1);
        assertGraveyardCount(playerB, "Dandan", 1); // same object, same count
        assertPermanentCount(playerA, "Dandan", 0);
    }

    /**
     * Memory Lapse returns a countered spell to the top of the (shared) library,
     * not to the graveyard.
     */
    @Test
    public void testMemoryLapse_spellGoesToLibraryNotGraveyard() {
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Island", 2);
        // Give playerA a Dandan to cast (separate from the deck's Dandans)
        addCard(Zone.HAND, playerA, "Dandan", 1);
        // Give playerB a Memory Lapse to counter with
        addCard(Zone.HAND, playerB, "Memory Lapse", 1);

        // Turn 1: playerA casts Dandan; playerB counters it with Memory Lapse
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Dandan");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Memory Lapse", "Dandan");

        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        // Dandan was Memory Lapsed: it goes to the library, NOT the graveyard
        assertGraveyardCount(playerA, "Dandan", 0); // not in graveyard
        assertPermanentCount(playerA, "Dandan", 0); // not on battlefield — spell was countered
        // The Dandan is somewhere in the shared library (exact count depends on opening draw)
    }
}
