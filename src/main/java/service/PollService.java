package service;

import model.Option;
import model.Poll;

import java.sql.*;
import java.util.*;

public class PollService {
    public void createPoll(String question, List<String> optionTexts) {
        try (Connection conn = DBConfig.getConnection()) {
            conn.setAutoCommit(false);
            String pollSQL = "INSERT INTO polls (question) VALUES (?)";
            try (PreparedStatement pollStmt = conn.prepareStatement(pollSQL, Statement.RETURN_GENERATED_KEYS)) {
                pollStmt.setString(1, question);
                pollStmt.executeUpdate();
                ResultSet rs = pollStmt.getGeneratedKeys();
                if (rs.next()) {
                    int pollId = rs.getInt(1);
                    String optSQL = "INSERT INTO options (poll_id, text) VALUES (?, ?)";
                    try (PreparedStatement optStmt = conn.prepareStatement(optSQL)) {
                        for (String text : optionTexts) {
                            optStmt.setInt(1, pollId);
                            optStmt.setString(2, text);
                            optStmt.addBatch();
                        }
                        optStmt.executeBatch();
                    }
                }
                conn.commit();
            }
        } catch (SQLException e) {
            System.out.println("Error creating poll: " + e.getMessage());
        }
    }

    public List<Poll> getPolls() {
        List<Poll> polls = new ArrayList<>();
        String pollSQL = "SELECT * FROM polls";
        String optSQL = "SELECT * FROM options WHERE poll_id = ?";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement pollStmt = conn.prepareStatement(pollSQL);
             ResultSet pollRs = pollStmt.executeQuery()) {

            while (pollRs.next()) {
                int pollId = pollRs.getInt("id");
                String question = pollRs.getString("question");

                List<Option> options = new ArrayList<>();
                try (PreparedStatement optStmt = conn.prepareStatement(optSQL)) {
                    optStmt.setInt(1, pollId);
                    try (ResultSet optRs = optStmt.executeQuery()) {
                        while (optRs.next()) {
                            options.add(new Option(
                                    optRs.getInt("id"),
                                    optRs.getString("text"),
                                    optRs.getInt("vote_count")
                            ));
                        }
                    }
                }
                polls.add(new Poll(pollId, question, options));
            }
        } catch (SQLException e) {
            System.out.println("Error loading polls: " + e.getMessage());
        }
        return polls;
    }

    public boolean vote(int pollId, String studentId, int optionIndex) {
        try (Connection conn = DBConfig.getConnection()) {
            String checkSQL = "SELECT * FROM votes WHERE poll_id = ? AND student_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSQL)) {
                checkStmt.setInt(1, pollId);
                checkStmt.setString(2, studentId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) return false;
                }
            }

            String insertVoteSQL = "INSERT INTO votes (poll_id, student_id) VALUES (?, ?)";
            String updateVoteSQL = "UPDATE options SET vote_count = vote_count + 1 WHERE poll_id = ? AND id = ?";

            int optionId = getPolls().get(pollId - 1).getOptions().get(optionIndex).getId();

            try (PreparedStatement voteStmt = conn.prepareStatement(insertVoteSQL);
                 PreparedStatement updateStmt = conn.prepareStatement(updateVoteSQL)) {

                voteStmt.setInt(1, pollId);
                voteStmt.setString(2, studentId);
                voteStmt.executeUpdate();

                updateStmt.setInt(1, pollId);
                updateStmt.setInt(2, optionId);
                updateStmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Error voting: " + e.getMessage());
            return false;
        }
    }

    public void showResults(int pollId) {
        String pollSQL = "SELECT question FROM polls WHERE id = ?";
        String optSQL = "SELECT text, vote_count FROM options WHERE poll_id = ?";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement pollStmt = conn.prepareStatement(pollSQL)) {
            pollStmt.setInt(1, pollId);
            try (ResultSet pollRs = pollStmt.executeQuery()) {
                if (pollRs.next()) {
                    System.out.println("\nResults for Poll: " + pollRs.getString("question"));
                    try (PreparedStatement optStmt = conn.prepareStatement(optSQL)) {
                        optStmt.setInt(1, pollId);
                        try (ResultSet optRs = optStmt.executeQuery()) {
                            int index = 1;
                            while (optRs.next()) {
                                System.out.println(index++ + ". " + optRs.getString("text") +
                                        " (" + optRs.getInt("vote_count") + " votes)");
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error showing results: " + e.getMessage());
        }
    }
}
