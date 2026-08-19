package service;
import model.GameMatch;
import model.PlayerScore;

import java.util.*;


public class GameStatistics {
    public static List<PlayerScore> calculateGlobalRanking(List<GameMatch> matches){
        Map<String, Integer> accumulatedScores = new HashMap<>();

        for (GameMatch match : matches){
            match.getKills().forEach((player, kills) ->
                    accumulatedScores.merge(player, kills, Integer:: sum));
        }

        List<PlayerScore> ranking = new ArrayList<>();
        for (Map.Entry<String, Integer> entry: accumulatedScores.entrySet()){
            ranking.add(new PlayerScore(entry.getKey(), entry.getValue()));
        }

        Collections.sort(ranking);
        return ranking;
    }
}
