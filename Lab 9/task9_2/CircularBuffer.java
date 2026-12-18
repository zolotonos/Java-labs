public class CircularBuffer<T> {
    private static class Node<T> {
        T value;
        Node<T> next;
    }

    private Node<T> head;
    private Node<T> tail;

    public CircularBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Розмір буфера має бути більшим за 0.");
        }
        Node<T> first = new Node<>();
        Node<T> curr = first;
        for (int i = 1; i <= capacity; i++) {
            curr.next = new Node<>();
            curr = curr.next;
        }
        curr.next = first;
        this.head = first;
        this.tail = first;
    }

    public synchronized void put(T item) throws InterruptedException {
        while (tail.next == head) {
            wait();
        }
        tail.value = item;
        tail = tail.next;
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (head == tail) {
            wait();
        }
        T item = head.value;
        head.value = null;
        head = head.next;
        notifyAll();
        return item;
    }
}