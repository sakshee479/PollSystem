package model;

import java.io.Serializable;

public class Option implements Serializable {
    private int id;
    private String text;
    private int voteCount;

    public Option(String text) {
        this.text = text;
        this.voteCount = 0;
    }

    public Option(int id, String text, int voteCount) {
        this.id = id;
        this.text = text;
        this.voteCount = voteCount;
    }

    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public int getVoteCount() {
        return voteCount;
    }

    @Override
    public String toString() {
        return text + " (" + voteCount + " votes)";
    }
}
