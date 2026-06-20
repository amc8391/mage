package mage.game;

import mage.game.match.MatchType;

public class DandanDuelType extends MatchType {

    public DandanDuelType() {
        this.name = "Dandan Duel";
        this.maxPlayers = 2;
        this.minPlayers = 2;
        this.numTeams = 0;
        this.useAttackOption = false;
        this.useRange = false;
        this.sideboardingAllowed = false;
    }

    protected DandanDuelType(final DandanDuelType matchType) {
        super(matchType);
    }

    @Override
    public DandanDuelType copy() {
        return new DandanDuelType(this);
    }
}
