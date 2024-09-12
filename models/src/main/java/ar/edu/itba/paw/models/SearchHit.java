package ar.edu.itba.paw.models;

import java.util.Objects;

public class SearchHit {
    private final String threadTitle;
    private final double scoreRank;

    public SearchHit(final String threadTitle, final double scoreRank) {
        this.threadTitle = threadTitle;
        this.scoreRank = scoreRank;
    }
    
    public String getThreadTitle() {return threadTitle;}
    
    public double getScoreRank() {return scoreRank;}
    
    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof SearchHit other))
            return false;

        return Objects.equals(threadTitle, other.getThreadTitle()) &&
                Objects.equals(scoreRank, other.getScoreRank());
    }

    @Override
    public int hashCode() {
        return Objects.hash(threadTitle, scoreRank);
    }

    @Override
    public String toString() {
        return String.format("%s[ThreadTitle=%s, ScoreRank=%.2f]", getClass().getSimpleName(), threadTitle, scoreRank);
    }
}
