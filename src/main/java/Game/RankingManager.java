package Game;

import java.util.*;

public class RankingManager {

    private static final int MAX_RANK = 10; // 상위 10명만 유지
    private final List<ScoreEntry> topScores = new ArrayList<>();

    // 점수 추가
    public void add(String name, int score, double time) {
        topScores.add(new ScoreEntry(name, score, time));

        // 점수 높은 순 → 점수 같으면 time 낮은 순
        topScores.sort((a, b) -> {
            if (b.score == a.score) {
                return Double.compare(a.time, b.time);
            }
            return b.score - a.score;
        });

        // 상위 10명만 유지
        if (topScores.size() > MAX_RANK) {
            topScores.remove(topScores.size() - 1);
        }
    }

    public List<ScoreEntry> getTopScores() {
        return Collections.unmodifiableList(topScores);
    }
}
