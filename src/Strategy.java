/** The computer opponents' betting rule, kept free of UI code so it can be tested. */
public final class Strategy {
    public enum Action { FOLD, CALL, RAISE }

    private Strategy() {}

    public static Action decide(double equity, int toCall, int pot, int opponents, boolean canRaise) {
        double potOdds = toCall == 0 ? 0 : (double) toCall / (pot + toCall);
        if (equity < potOdds) return Action.FOLD;
        double raiseThreshold = Math.min(0.85, 1.6 / (opponents + 1));
        return canRaise && equity > raiseThreshold ? Action.RAISE : Action.CALL;
    }
}
