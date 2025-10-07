import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Main {
    public static BlockingQueue<String> queueA = new ArrayBlockingQueue<>(100);
    public static BlockingQueue<String> queueB = new ArrayBlockingQueue<>(100);
    public static BlockingQueue<String> queueC = new ArrayBlockingQueue<>(100);
    public static int numberOfLines = 10_000;
    public static int numberOfChar = 100_000;

    public static void main(String[] args) {
        new Thread(() -> {
            for (int i = 0; i < numberOfLines; i++) {
                String text = generateText("abc", numberOfChar);
                try {
                    queueA.put(text);
                    queueB.put(text);
                    queueC.put(text);
                } catch (InterruptedException e) {
                    System.out.println(e.getMessage());
                }
            }
        }).start();
        new Thread(() -> {
            try {
                printText('a', queueA);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
        new Thread(() -> {
            try {
                printText('b', queueB);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
        new Thread(() -> {
            try {
                printText('c', queueC);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    public static void printText(char symbol, BlockingQueue<String> blockingQueue) throws InterruptedException {
        int max = 0;
        for (int i = 0; i < numberOfLines; i++) {
            String t = blockingQueue.take();
            int value = Math.toIntExact(t.chars().filter(c -> c == symbol).count());
            if (value > max) {
                max = value;
            }
        }
        System.out.println("Максимальное количество символов " + symbol + " в строках  - " + max);
    }
}