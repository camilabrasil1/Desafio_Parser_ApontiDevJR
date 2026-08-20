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
                "total_kills: " + totalKills + ",\n" +
                "players: " + players + ",\n" +
                "kills: " + kills + ",\n" +
                "kills_by_means: " + killsByMeans +", \n" +
                "}";
    }


public String toJson() {
    //Formata a lista de players
    StringBuilder playersJson = new StringBuilder("[");
    int pCount = 0;
    for (String player : players) {
        playersJson.append("\"").append(player).append("\"");
        if (++pCount < players.size()) playersJson.append(", ");
    }
    playersJson.append("]");

    //Formata o mapa de kills
    StringBuilder killsJson = new StringBuilder("{");
    int kCount = 0;
    for (Map.Entry<String, Integer> entry : kills.entrySet()) {
        killsJson.append("\"").append(entry.getKey()).append("\": ").append(entry.getValue());
        if (++kCount < kills.size()) killsJson.append(", ");
    }
    killsJson.append("}");

    StringBuilder meansJson = new StringBuilder("{");
    int mCount = 0;
    for (Map.Entry<String, Integer> entry : killsByMeans.entrySet()) {
        meansJson.append("\"").append(entry.getKey()).append("\": ").append(entry.getValue());
        if (++mCount < killsByMeans.size()) meansJson.append(", ");
    }
    meansJson.append("}");

    return String.format("{\n" +
            "    \"total_kills\": %d,\n" +
            "    \"players\": %s,\n" +
            "    \"kills\": %s,\n" +
            "    \"kills_by_means\": %s\n" +
            "  }", totalKills, playersJson, killsJson, meansJson);
}
}



