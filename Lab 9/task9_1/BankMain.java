import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class BankMain {
    private static final int ACCOUNTS_COUNT = 200;
    private static final int THREADS_COUNT = 2000;
    private static final int TRANSFERS_PER_THREAD = 5;

    public static void main(String[] args) throws InterruptedException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        Bank bank = new Bank();
        Random initRandom = new Random();
        Account[] accounts = new Account[ACCOUNTS_COUNT];

        for (int i = 0; i < ACCOUNTS_COUNT; i++) {
            accounts[i] = new Account(initRandom.nextInt(1000) + 100);
        }

        long totalBefore = getTotalBalance(accounts);
        System.out.println("Кількість рахунків: " + ACCOUNTS_COUNT);
        System.out.println("Кількість потоків: " + THREADS_COUNT);
        System.out.println("Сума грошей до переказів: " + totalBefore);

        Thread[] threads = new Thread[THREADS_COUNT];
        for (int i = 0; i < THREADS_COUNT; i++) {
            threads[i] = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                for (int j = 0; j < TRANSFERS_PER_THREAD; j++) {
                    int fromIdx = random.nextInt(ACCOUNTS_COUNT);
                    int toIdx = random.nextInt(ACCOUNTS_COUNT);
                    int amount = random.nextInt(500) + 1;
                    bank.transfer(accounts[fromIdx], accounts[toIdx], amount);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long totalAfter = getTotalBalance(accounts);
        System.out.println("Сума грошей після переказів: " + totalAfter);
        System.out.println("Суми збігаються: " + (totalBefore == totalAfter));
    }

    private static long getTotalBalance(Account[] accounts) {
        long sum = 0;
        for (Account account : accounts) {
            sum += account.getBalance();
        }
        return sum;
    }
}