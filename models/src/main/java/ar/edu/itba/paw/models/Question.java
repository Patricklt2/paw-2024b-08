package ar.edu.itba.paw.models;

import java.util.Objects;

public class Question extends Identified<Long>{
    private String title;
    private String description;
    private String user;
    private long votes;
    private long answers;

    // Constructor
    public Question(long id, String title, String description, String user, long votes, long answers) {
        super(id);
        this.title = title;
        this.description = description;
        this.user = user;
        this.votes = votes;
        this.answers = answers;
    }

    // Getters y Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public long getVotes() {
        return votes;
    }

    public void setVotes(int votes) {
        this.votes = votes;
    }

    public long getAnswers() {
        return answers;
    }

    public void setAnswers(int answers) {
        this.answers = answers;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof Question other))
            return false;

        return Objects.equals(title, other.getTitle()) &&
                Objects.equals(user, other.getUser()) &&
                Objects.equals(description, other.getDescription()) &&
                Objects.equals(votes, other.getVotes()) &&
                Objects.equals(answers, other.getAnswers());
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, description, user, votes, answers, getId());
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s, title=%s, #votes=%d, #answers=%d]", getClass().getSimpleName(), getId().toString(), title, votes, answers);
    }
}

