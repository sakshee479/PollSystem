package service;

import model.Poll;
import model.Option;

import java.util.*;

public class PollSystem {
    private static Scanner sc = new Scanner(System.in);
    private static PollService pollService = new PollService();
    private static Set<String> registeredStudentIds = new HashSet<>();
    private static String currentStudentId = null;

    public static void main(String[] args) {
        System.out.println("Welcome to the Poll System (MySQL Version)!");

        while (true) {
            System.out.println("\n==== Poll System Menu ====");
            if (currentStudentId == null) {
                System.out.println("1. Register Student ID");
                System.out.println("2. Exit");
                System.out.print("Enter choice: ");

                int choice = readInt();

                if (choice == 1) {
                    System.out.print("Enter a unique student ID: ");
                    String newId = sc.nextLine().trim();
                    if (registeredStudentIds.contains(newId)) {
                        System.out.println("This Student ID already exists. Please enter a unique ID.");
                    } else {
                        registeredStudentIds.add(newId);
                        currentStudentId = newId;
                        System.out.println("Student ID " + currentStudentId + " has been successfully registered.");
                    }
                } else if (choice == 2) {
                    System.out.println("Exiting Poll System...");
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } else {
                System.out.println("Logged in as: " + currentStudentId);
                System.out.println("1. Create Poll");
                System.out.println("2. List All Polls");
                System.out.println("3. Vote in Poll");
                System.out.println("4. View Poll Results");
                System.out.println("5. Switch Student");
                System.out.println("6. Exit");
                System.out.print("Enter choice: ");

                int choice = readInt();

                switch (choice) {
                    case 1 -> createPoll(currentStudentId);
                    case 2 -> listPolls();
                    case 3 -> voteInPoll(currentStudentId);
                    case 4 -> viewResults();
                    case 5 -> {
                        currentStudentId = null;
                        System.out.println("Student switched. Please register or log in with a different ID.");
                    }
                    case 6 -> {
                        System.out.println("Exiting Poll System...");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            }
        }
    }

    private static int readInt() {
        int num = -1;
        try {
            num = sc.nextInt();
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
        } finally {
            sc.nextLine();
        }
        return num;
    }

    private static void createPoll(String studentId) {
        System.out.print("Enter poll question: ");
        String question = sc.nextLine();

        System.out.print("How many options? ");
        int count = readInt();
        if (count <= 0) return;

        List<String> optionTexts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            System.out.print("Enter option " + (i + 1) + ": ");
            optionTexts.add(sc.nextLine());
        }

        pollService.createPoll(question, optionTexts);
        System.out.println("Poll created successfully.");
    }

    private static void listPolls() {
        List<Poll> polls = pollService.getPolls();
        if (polls.isEmpty()) {
            System.out.println("No polls available.");
        } else {
            System.out.println("\nList of Available Polls:");
            for (Poll poll : polls) {
                System.out.println(poll.getId() + ". " + poll.getQuestion());
            }
        }
    }

    private static void voteInPoll(String studentId) {
        listPolls();
        System.out.print("Choose poll ID to vote: ");
        int pollId = readInt();

        List<Poll> polls = pollService.getPolls();
        Poll selectedPoll = null;
        for (Poll p : polls) {
            if (p.getId() == pollId) {
                selectedPoll = p;
                break;
            }
        }

        if (selectedPoll == null) {
            System.out.println("Invalid poll selection.");
            return;
        }

        List<Option> options = selectedPoll.getOptions();
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i).getText());
        }

        System.out.print("Choose option number: ");
        int optionIndex = readInt() - 1;
        if (optionIndex < 0 || optionIndex >= options.size()) {
            System.out.println("Invalid option.");
            return;
        }

        int choice = 0;
        if (choice == 1) {
            System.out.print("Enter a unique student ID: ");
            String newId = sc.nextLine().trim();
            if (registeredStudentIds.contains(newId)) {
                System.out.println("This Student ID already exists. Please enter a unique ID.");
            } else {
                registeredStudentIds.add(newId);
                currentStudentId = newId;
                System.out.println("Student ID " + currentStudentId + " has been successfully registered.");
            }
        }

        boolean success = pollService.vote(pollId, studentId, optionIndex);
        System.out.println(success ? "Vote recorded!" : "You already voted or error occurred.");
    }

    private static void viewResults() {
        listPolls();
        System.out.print("Enter poll ID to view results: ");
        int pollId = readInt();
        pollService.showResults(pollId);
    }
}
