package ar.edu.itba.paw.models;

public class Question {
    private int id;
    private String title;
    private String description;
    private String user;
    private int votes;
    private int answers;

    // Constructor
    public Question(int id, String title, String description, String user, int votes, int answers) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.user = user;
        this.votes = votes;
        this.answers = answers;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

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

    public int getVotes() {
        return votes;
    }

    public void setVotes(int votes) {
        this.votes = votes;
    }

    public int getAnswers() {
        return answers;
    }

    public void setAnswers(int answers) {
        this.answers = answers;
    }
}

