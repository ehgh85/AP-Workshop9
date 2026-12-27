import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    static class FileAnalyzer implements Runnable {

        private Path filePath;

        private Set<String> uniqueWords = new HashSet<>();

        private String longestWord = "";
        private String shortestWord = "";

        private int totalWords = 0;
        private int totalLength = 0;

        public FileAnalyzer(Path filePath) {
            this.filePath = filePath;
        }

        @Override
        public void run() {

            try (BufferedReader reader = Files.newBufferedReader(filePath)) {

                String word;

                while ((word = reader.readLine()) != null) {

                    word = word.trim();

                    if (word.isEmpty()) {
                        continue;
                    }

                    uniqueWords.add(word);

                    totalWords++;
                    totalLength += word.length();

                    if (longestWord.isEmpty() || word.length() > longestWord.length()) {
                        longestWord = word;
                    }

                    if (shortestWord.isEmpty() || word.length() < shortestWord.length()) {
                        shortestWord = word;
                    }
                }

            } catch (IOException e) {
                System.out.println("Error reading: " + filePath);
                e.printStackTrace();
            }
        }

        public Set<String> getUniqueWords() {
            return uniqueWords;
        }

        public String getLongestWord() {
            return longestWord;
        }

        public String getShortestWord() {
            return shortestWord;
        }

        public int getTotalWords() {
            return totalWords;
        }

        public int getTotalLength() {
            return totalLength;
        }
    }

    public static void main(String[] args) {

        Path folderPath = Paths.get("assets");

        ExecutorService executorService = Executors.newFixedThreadPool(10);

        FileAnalyzer[] analyzers = new FileAnalyzer[20];

        for (int i = 0; i < 20; i++) {

            Path filePath = folderPath.resolve("file_" + (i + 1) + ".txt");

            analyzers[i] = new FileAnalyzer(filePath);

            executorService.execute(analyzers[i]);
        }

        executorService.shutdown();

        try {
            boolean finished = executorService.awaitTermination(1, TimeUnit.HOURS);

            if (!finished) {
                executorService.shutdownNow();
                System.out.println("Tasks did not finish in time.");
                return;
            }

        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
            System.out.println("Main thread was interrupted.");
            return;
        }

        Set<String> allUniqueWords = new HashSet<>();

        String longestWord = "";
        String shortestWord = "";

        int totalWords = 0;
        int totalLength = 0;

        for (int i = 0; i < 20; i++) {

            FileAnalyzer analyzer = analyzers[i];

            allUniqueWords.addAll(analyzer.getUniqueWords());

            totalWords += analyzer.getTotalWords();
            totalLength += analyzer.getTotalLength();

            String currentLongest = analyzer.getLongestWord();
            String currentShortest = analyzer.getShortestWord();

            if (!currentLongest.isEmpty() && (longestWord.isEmpty() || currentLongest.length() > longestWord.length())) {
                longestWord = currentLongest;
            }

            if (!currentShortest.isEmpty() &&
                    (shortestWord.isEmpty() || currentShortest.length() < shortestWord.length())) {
                shortestWord = currentShortest;
            }
        }

        double averageLength = 0;

        if (totalWords > 0) {
            averageLength = (double) totalLength / totalWords;
        }

        System.out.println("Number of unique words: " + allUniqueWords.size());

        System.out.println("Longest word: " + longestWord);
        System.out.println("Longest word length: " + longestWord.length());

        System.out.println("Shortest word: " + shortestWord);
        System.out.println("Shortest word length: " + shortestWord.length());

        System.out.println("Average word length: " + averageLength);

        System.out.println("Total words: " + totalWords);
    }
}
