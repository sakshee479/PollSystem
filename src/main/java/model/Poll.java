package model;

import java.io.Serializable;
import java.util.*;

public class Poll implements Serializable {
    private int id;
    private String question;
    private List<Option> options;

    public Poll(int id, String question, List<Option> options) {
        this.id = id;
        this.question = question;
        this.options = options;
    }

    public int getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public List<Option> getOptions() {
        return options;
    }

    public void displayResults() {
        System.out.println("\nResults for Poll: " + question);
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }
    }
}