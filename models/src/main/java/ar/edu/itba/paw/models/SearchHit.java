package ar.edu.itba.paw.models;

import java.util.Objects;

public class SearchHit {
    private final UserThread thread;
    private final double scoreRank;

    public SearchHit(final UserThread thread, final double scoreRank) {
        this.thread = thread;
        this.scoreRank = scoreRank;
    }
    
    public UserThread getThread() {return thread;}
    
    public double getScoreRank() {return scoreRank;}
    
    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof SearchHit other))
            return false;

        return Objects.equals(thread, other.getThread()) &&
                Objects.equals(scoreRank, other.getScoreRank());
    }

    @Override
    public int hashCode() {
        return Objects.hash(thread, scoreRank);
    }

    @Override
    public String toString() {
        return String.format("%s[ThreadTitle=%s, ScoreRank=%.2f]", getClass().getSimpleName(), thread.getTitle(), scoreRank);
    }
}
