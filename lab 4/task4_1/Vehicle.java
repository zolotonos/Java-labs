import java.util.ArrayList;
import java.util.List;

public abstract class Vehicle<T extends Human> {
    private final int maxSeats;
    protected final List<T> passengers = new ArrayList<>();

    public Vehicle(int maxSeats) {
        if (maxSeats <= 0) {
            throw new IllegalArgumentException("Кількість місць має бути більшою за 0.");
        }
        this.maxSeats = maxSeats;
    }

    public int getMaxSeats() {
        return maxSeats;
    }

    public int getOccupiedSeats() {
        return passengers.size();
    }

    public void boardPassenger(T passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Пасажир не може бути null.");
        }
        if (passengers.size() >= maxSeats) {
            throw new IllegalStateException("У транспортному засобі немає вільних місць.");
        }
        if (passengers.contains(passenger)) {
            throw new IllegalArgumentException("Цей пасажир вже у транспортному засобі.");
        }
        passengers.add(passenger);
    }

    public void disembarkPassenger(T passenger) {
        if (!passengers.remove(passenger)) {
            throw new IllegalArgumentException("Вказаний пасажир не перебуває у транспортному засобі.");
        }
    }
}