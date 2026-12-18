import java.util.concurrent.atomic.AtomicInteger;

public class Account {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private final int id;
    private int balance;

    public Account(int initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Баланс не може бути від'ємним.");
        }
        this.id = NEXT_ID.getAndIncrement();
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public int getBalance() {
        return balance;
    }

    public void withdraw(int amount) {
        if (amount < 0 || balance < amount) {
            throw new IllegalArgumentException("Недостатньо коштів або некоректна сума.");
        }
        balance -= amount;
    }

    public void deposit(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Сума не може бути від'ємною.");
        }
        balance += amount;
    }
}