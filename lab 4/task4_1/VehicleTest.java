import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class VehicleTest {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        testBusAndTaxiAcceptAllPassengers();
        testSpecializedVehicles();
        testOverflowThrowsException();
        testDisembarkMissingThrowsException();
        testRoadHumanCount();

        System.out.println("Усі модульні тести успішно пройдено.");
    }

    private static void testBusAndTaxiAcceptAllPassengers() {
        Bus bus = new Bus(3);
        Human regular = new Human("Іван");
        Firefighter firefighter = new Firefighter("Олег");
        Policeman policeman = new Policeman("Тарас");

        bus.boardPassenger(regular);
        bus.boardPassenger(firefighter);
        bus.boardPassenger(policeman);

        assertEquals(3, bus.getMaxSeats(), "Максимум місць в автобусі");
        assertEquals(3, bus.getOccupiedSeats(), "Зайнято місць в автобусі");

        Taxi taxi = new Taxi(2);
        taxi.boardPassenger(regular);
        taxi.boardPassenger(policeman);
        assertEquals(2, taxi.getOccupiedSeats(), "Зайнято місць у таксі");

        System.out.println("[OK] Автобус і таксі перевозять будь-яких пасажирів.");
    }

    private static void testSpecializedVehicles() {
        FireTruck fireTruck = new FireTruck(2);
        Firefighter f1 = new Firefighter("Андрій");
        Firefighter f2 = new Firefighter("Максим");
        fireTruck.boardPassenger(f1);
        fireTruck.boardPassenger(f2);
        fireTruck.disembarkPassenger(f1);
        assertEquals(1, fireTruck.getOccupiedSeats(), "Зайнято місць у пожежній машині");

        PoliceCar policeCar = new PoliceCar(2);
        Policeman p1 = new Policeman("Дмитро");
        policeCar.boardPassenger(p1);
        assertEquals(1, policeCar.getOccupiedSeats(), "Зайнято місць у поліцейській машині");

        System.out.println("[OK] Спецтранспорт перевозить лише відповідних пасажирів.");
    }

    private static void testOverflowThrowsException() {
        Taxi taxi = new Taxi(1);
        taxi.boardPassenger(new Human("Олена"));

        boolean thrown = false;
        try {
            taxi.boardPassenger(new Human("Марія"));
        } catch (IllegalStateException e) {
            thrown = true;
        }
        assertTrue(thrown, "Має виникати виняток при переповненні місць");
        System.out.println("[OK] Виняток при переповненні салону спрацював коректно.");
    }

    private static void testDisembarkMissingThrowsException() {
        PoliceCar policeCar = new PoliceCar(2);
        Policeman p1 = new Policeman("Сергій");
        Policeman p2 = new Policeman("Віктор");
        policeCar.boardPassenger(p1);

        boolean thrown = false;
        try {
            policeCar.disembarkPassenger(p2);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        assertTrue(thrown, "Має виникати виняток при висадці відсутнього пасажира");
        System.out.println("[OK] Виняток при висадці відсутнього пасажира спрацював коректно.");
    }

    private static void testRoadHumanCount() {
        Bus bus = new Bus(10);
        bus.boardPassenger(new Human("Пасажир 1"));
        bus.boardPassenger(new Firefighter("Пожежник 1"));

        FireTruck fireTruck = new FireTruck(4);
        fireTruck.boardPassenger(new Firefighter("Пожежник 2"));

        PoliceCar policeCar = new PoliceCar(2);
        policeCar.boardPassenger(new Policeman("Поліцейський 1"));
        policeCar.boardPassenger(new Policeman("Поліцейський 2"));

        Road road = new Road();
        road.addCarToRoad(bus);
        road.addCarToRoad(fireTruck);
        road.addCarToRoad(policeCar);

        assertEquals(5, road.getCountOfHumans(), "Загальна кількість людей на дорозі");
        System.out.println("[OK] Підрахунок людей на дорозі (5 осіб) виконано правильно.");
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + ": очікувалось " + expected + ", отримано " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}