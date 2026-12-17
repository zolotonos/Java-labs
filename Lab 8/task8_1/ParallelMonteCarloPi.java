import java.util.Locale;

public class ParallelMonteCarloPi {
    private static final long ITERATIONS = 1_000_000_000L;

    public static void main(String[] args) {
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

        System.out.println("THREADS " + threadsCount);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
    }
}