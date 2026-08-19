package model;

public record PlayerScore(String playerName, int totalKills) implements  Comparable<PlayerScore> {

    @Override
    public int compareTo(PlayerScore other){
        int killlComparison = Integer.compare(other.totalKills, this.totalKills);
        if (killlComparison != 0){
            return killlComparison;
        }

        return this.playerName.compareToIgnoreCase(other.playerName);
    }
}
