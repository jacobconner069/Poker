import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Monte Carlo estimate of a hand's share of the pot. Uses only cards the player can see. */
public final class Equity {
    private Equity() {}

    public static double estimate(List<String> hole, List<String> board, int opponents, int trials, Random rng) {
        List<String> unseen = new ArrayList<>();
        Deck deck = new Deck();
        for (String c = deck.dealCard(); c != null; c = deck.dealCard()) unseen.add(c);
        unseen.removeAll(hole);
        unseen.removeAll(board);

        double total = 0;
        for (int t = 0; t < trials; t++) {
            Collections.shuffle(unseen, rng);
            int next = 0;
            List<String> table = new ArrayList<>(board);
            while (table.size() < 5) table.add(unseen.get(next++));
            List<String> mine = new ArrayList<>(table);
            mine.addAll(hole);
            List<Integer> myScore = HandEvaluator.evaluate(mine);

            int ties = 0;
            boolean lost = false;
            for (int o = 0; o < opponents && !lost; o++) {
                List<String> theirs = new ArrayList<>(table);
                theirs.add(unseen.get(next++));
                theirs.add(unseen.get(next++));
                int cmp = HandEvaluator.compare(myScore, HandEvaluator.evaluate(theirs));
                if (cmp < 0) lost = true;
                else if (cmp == 0) ties++;
            }
            if (!lost) total += 1.0 / (ties + 1);
        }
        return total / trials;
    }
}
