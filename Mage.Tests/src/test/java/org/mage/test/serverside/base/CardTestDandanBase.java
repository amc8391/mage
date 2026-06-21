package org.mage.test.serverside.base;

import mage.constants.MultiplayerAttackOption;
import mage.constants.RangeOfInfluence;
import mage.game.DandanDuel;
import mage.game.Game;
import mage.game.GameException;
import mage.game.mulligan.MulliganType;
import org.mage.test.serverside.base.impl.CardTestPlayerAPIImpl;

import java.io.FileNotFoundException;

/**
 * Base class for Dandân (Forgetful Fish) format integration tests.
 * Both players use an 80-card shared library and graveyard.
 */
public abstract class CardTestDandanBase extends CardTestPlayerAPIImpl {

    public CardTestDandanBase() {
        super();
        this.deckNameA = "Dandan.dck";
        this.deckNameB = "Dandan.dck";
    }

    @Override
    protected Game createNewGameAndPlayers() throws GameException, FileNotFoundException {
        // 80-card minimum, 20 starting life, 7 starting hand size, 1 free mulligan
        Game game = new DandanDuel(
                MultiplayerAttackOption.LEFT,
                RangeOfInfluence.ONE,
                MulliganType.GAME_DEFAULT.getMulligan(1),
                80,
                20,
                7
        );
        playerA = createPlayer(game, "PlayerA", deckNameA);
        playerB = createPlayer(game, "PlayerB", deckNameB);
        return game;
    }
}
