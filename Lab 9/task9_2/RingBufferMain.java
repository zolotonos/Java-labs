import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class RingBufferMain {
    private static final int BUFFER_CAPACITY = 10;
    private static final int PRODUCERS_COUNT = 5;
    private static final int TRANSLATORS_COUNT = 2;
    private static final int MESSAGES_TO_READ = 100;

    public static void main(String[] args) throws InterruptedException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        CircularBuffer<String> firstBuffer = new CircularBuffer<>(BUFFER_CAPACITY);
        CircularBuffer<String> secondBuffer = new CircularBuffer<>(BUFFER_CAPACITY);

        for (int i = 1; i <= PRODUCERS_COUNT; i++) {
            final int producerId = i;
            Thread producer = new Thread(() -> {
                int messageNumber = 1;
                while (true) {
                    String message = "Потік № " + producerId + " згенерував повідомлення " + messageNumber++;
                    try {
                        firstBuffer.put(message);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            producer.setDaemon(true);
            producer.start();
        }

        for (int i = 1; i <= TRANSLATORS_COUNT; i++) {
            final int translatorId = i;
            Thread translator = new Thread(() -> {
                while (true) {
                    try {
                        String received = firstBuffer.take();
                        String translated = "Потік № " + translatorId + " переклав повідомлення: " + received;
                        secondBuffer.put(translated);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            translator.setDaemon(true);
            translator.start();
        }

        for (int i = 1; i <= MESSAGES_TO_READ; i++) {
            System.out.println(i + ". " + secondBuffer.take());
        }
    }
}