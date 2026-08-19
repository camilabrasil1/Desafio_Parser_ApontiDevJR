package model;
import java.util.*;

public class GameMatch {
    private final int id;
    private int totalKills;
    private final Set<String> players;
    private final Map<String, Integer> kills;
    private final Map<String, Integer> killsByMeans;

    public  GameMatch(int id){
        this.id = id;
        this.totalKills = 0;
        this.players = new HashSet<>();
        this.kills = new HashMap<>();
        this.killsByMeans = new HashMap<>();
    }


    public void GameMatch(int id){
        if (player != null && !player.isBlank() && !"<world>".equalsIgnoreCase(player)) {
            players.add(player);
            kills.putIfAbsent(player, 0);
        }
    }

    public void addPlayer(String player) {
        if (player != null && !player.isBlank() && !"<world>".equalsIgnoreCase(player)) {
            this.players.add(player);
            this.kills.putIfAbsent(player, 0);
        }
    }

    public void recordKill(String killer, String victim, String meansOfDeath){
        this.totalKills++;
        addPlayer(victim);
        killsByMeans.merge(meansOfDeath, 1, Integer::sum);

        //Cena 1: Morreu para mundo
        if ("<world>".equalsIgnoreCase(killer)){
            kills.computeIfPresent(victim, (p, score) -> score -1);
            return;
        }

        //Cena 2: Suicidio
        if (killer.equals(victim)){
            kills.computeIfPresent(killer, (p, score) -> score -1);
            return;
        }

        //Cena 3: kill valido
        addPlayer(killer);
        kills.computeIfPresent(killer, (p, score) -> score +1);
    }
    public int getId() {return id;}
    public int getTotalKills() {return totalKills;}
    public Set<String> getPlayers() {return players;}
    public Map<String, Integer> getKills() {return kills;}
    public Map<String, Integer> getKillsByMeans() {return killsByMeans;}

    @Override
    public  String toString(){
        return "game_" + id + ": {\n" +
                "total_kills:" + ",\n" +
                "players: " + players + ",\n" +
                "kills: " + kills + ",\n" +
                "kills_by_means: " + killsByMeans +", \n" +
                "}";
    }
}


