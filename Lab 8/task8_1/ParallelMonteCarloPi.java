import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class ParallelMonteCarloPi {
    private static final long ITERATIONS = 1_000_000_000L;

    public static void main(String[] args) throws InterruptedException {
        if (args.length != 1) {
            System.out.println("Usage: java ParallelMonteCarloPi <threads>");
            return;
        }

        int threadsCount;
        try {
            threadsCount = Integer.parseInt(args[0]);
            if (threadsCount <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.out.println("Number of threads must be a positive integer.");
            return;
        }

        Thread[] threads = new Thread[threadsCount];
        long[] hits = new long[threadsCount];
        long baseChunk = ITERATIONS / threadsCount;
        long remainder = ITERATIONS % threadsCount;

        long startTime = System.nanoTime();

        for (int i = 0; i < threadsCount; i++) {
            final int index = i;
            final long iterationsForThread = baseChunk + (i < remainder ? 1 : 0);
            threads[i] = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                long insideCircle = 0;
                for (long j = 0; j < iterationsForThread; j++) {
                    double x = random.nextDouble();
                    double y = random.nextDouble();
                    if (x * x + y * y <= 1.0) {
                        insideCircle++;
                    }
                }
                hits[index] = insideCircle;
            });
            threads[i].start();
        }

        long totalInside = 0;
        for (int i = 0; i < threadsCount; i++) {
            threads[i].join();
            totalInside += hits[i];
        }

        long endTime = System.nanoTime();
        double elapsedMs = (endTime - startTime) / 1_000_000.0;
        double pi = 4.0 * totalInside / ITERATIONS;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.println("THREADS " + threadsCount);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", elapsedMs);
    }
}