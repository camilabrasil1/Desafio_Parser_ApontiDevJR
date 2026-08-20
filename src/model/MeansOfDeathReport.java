package model;

public record MeansOfDeathReport(String means, int count) implements Comparable<MeansOfDeathReport> {

    @Override
    public int compareTo(MeansOfDeathReport other){
        int countComparison = Integer.compare(other.count, this.count);
        if (countComparison != 0){
            return countComparison;
        }

        return this.means.compareToIgnoreCase(other.means);
    }
}
