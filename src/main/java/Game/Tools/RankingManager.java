package Game.Tools;

import java.util.*;

import Game.GameManagement.ScoreEntry;

public class RankingManager {

    private static final int MAX_RANK = 5;
    private final List<ScoreEntry> topScores = new ArrayList<>();

    public void add(String name, int score, double time) {
        topScores.add(new ScoreEntry(name, score, time));

        topScores.sort((a, b) -> {
            if (b.score == a.score) {
                return Double.compare(a.time, b.time);
            }
            return b.score - a.score;
        });

        if (topScores.size() > MAX_RANK) {
            topScores.remove(topScores.size() - 1);
        }
    }

    public List<ScoreEntry> getTopScores() {
        return Collections.unmodifiableList(topScores);
    }
}
