import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

public class ReadTheJSON {

    static class Question {
        String question;
        List<String> answers;
        String correct;
    }

    static List<Question> loadQuestionsFromFile(String filename) {
        try (FileReader fileReader = new FileReader(filename)) {
            JsonReader jsonReader = new JsonReader(fileReader);
            jsonReader.setLenient(true); // Allows for non-strict JSON

            Gson gson = new Gson();
            List<Question> questions = gson.fromJson(jsonReader, new TypeToken<List<Question>>(){}.getType());

            if (questions == null) {
                System.out.println("Error: No questions found in JSON file.");
                return Collections.emptyList();
            }
            return questions;
        } catch (IOException e) {
            System.out.println("Error reading questions file: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    static int askQuestion(Question q, Scanner scanner) {
        List<String> shuffledAnswers = new ArrayList<>(q.answers);
        Collections.shuffle(shuffledAnswers);

        System.out.println(q.question);
        for (int i = 0; i < shuffledAnswers.size(); i++) {
            System.out.println((i + 1) + ". " + shuffledAnswers.get(i));
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<String> future = executor.submit(() -> {
            System.out.print("Type the number of your answer (30 seconds): ");
            return scanner.nextLine();
        });

        String input = null;
        try {
            input = future.get(30, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            System.out.println("\nTime's up! You didn't answer in 30 seconds.");
            future.cancel(true);
        } catch (Exception e) {
            System.out.println("Error occurred.");
        }
        executor.shutdownNow();

        if (input == null || input.trim().isEmpty()) {
            return 0;
        }
        int idx;
        try {
            idx = Integer.parseInt(input.trim()) - 1;
        } catch (Exception e) {
            System.out.println("Invalid input.");
            return 0;
        }

        if (idx < 0 || idx >= shuffledAnswers.size()) {
            System.out.println("Invalid choice.");
            return 0;
        }
        String chosen = shuffledAnswers.get(idx);
        if (chosen.equals(q.correct)) {
            System.out.println("Correct!");
            return 1;
        } else {
            System.out.println("Wrong! The correct answer was: " + q.correct);
            return 0;
        }
    }

    public static void main(String[] args) {
        String filename = "json text.json"; // Replace with your JSON file name
        List<Question> questions = loadQuestionsFromFile(filename);
        if (questions.isEmpty()) {
            System.out.println("No questions loaded. Exiting.");
            return;
        }
        Collections.shuffle(questions);
        int numQuestions = Math.min(15, questions.size());
        List<Question> quizQuestions = questions.subList(0, numQuestions);
        Scanner scanner = new Scanner(System.in);
        int score = 0;

        for (Question q : quizQuestions) {
            score += askQuestion(q, scanner);
            System.out.println();
        }
        System.out.println("Quiz Complete! Your score: " + score + "/" + quizQuestions.size());
        scanner.close();
    }
}