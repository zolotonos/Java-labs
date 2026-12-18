import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoinArraySum {
    private static final int ARRAY_SIZE = 1_000_000;
    private static final int THRESHOLD = 20;

    private static class ArraySumTask extends RecursiveTask<Long> {
        private final int[] array;
        private final int start;
        private final int end;

        ArraySumTask(int[] array, int start, int end) {
            this.array = array;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {
            int length = end - start;
            if (length < THRESHOLD) {
                long sum = 0;
                for (int i = start; i < end; i++) {
                    sum += array[i];
                }
                return sum;
            }

            int mid = start + length / 2;
            ArraySumTask left = new ArraySumTask(array, start, mid);
            ArraySumTask right = new ArraySumTask(array, mid, end);
            left.fork();
            long rightResult = right.compute();
            long leftResult = left.join();
            return leftResult + rightResult;
        }
    }

    private static int[] generateArray(int size) {
        Random random = new Random();
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(101);
        }
        return array;
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        int[] array = generateArray(ARRAY_SIZE);

        ForkJoinPool pool = new ForkJoinPool();
        long sum;
        try {
            sum = pool.invoke(new ArraySumTask(array, 0, array.length));
        } finally {
            pool.shutdown();
        }

        System.out.println("Розмір масиву: " + array.length);
        System.out.println("Сума елементів (ForkJoin): " + sum);
    }
}