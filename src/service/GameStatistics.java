package service;
import model.GameMatch;
import model.MeansOfDeathReport;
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

    public static List<MeansOfDeathReport> calculateGlobalMeansOfDeath(List<GameMatch> matches){
        Map<String, Integer> accumulatedMeans = new HashMap<>();

        for (GameMatch match : matches) {
            match.getKillsByMeans().forEach((means, count) ->
                    accumulatedMeans.merge(means, count, Integer::sum)
            );
        }

        List<MeansOfDeathReport> report = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : accumulatedMeans.entrySet()){
            report.add(new MeansOfDeathReport(entry.getKey(), entry.getValue()));
        }

        Collections.sort(report);
        return report;
    }
}
