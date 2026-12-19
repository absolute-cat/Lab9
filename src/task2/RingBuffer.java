package task2;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Потокобезпечний кільцевий буфер на основі зв'язного списку,
 * замкненого в кільце.
 *
 * Значення зберігаються за допомогою двох покажчиків: head (головний)
 * та tail (кінцевий). При додаванні tail зсувається вперед, при
 * видобуванні - зсувається head. Коли head == tail, буфер порожній.
 * Щоб відрізнити "повний" від "порожній", у кільці створюється на один
 * вузол більше за ємність, а буфер вважається повним, коли tail.next == head.
 */
public class RingBuffer<T> {

    private static final class Node<T> {
        T value;
        Node<T> next;
    }

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    private Node<T> head;   // звідси читаємо
    private Node<T> tail;   // сюди пишемо
    private int size;
    private final int capacity;

    public RingBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Ємність має бути додатною");
        }
        this.capacity = capacity;

        // capacity + 1 вузлів, замкнених у кільце
        Node<T> first = new Node<>();
        Node<T> current = first;
        for (int i = 0; i < capacity; i++) {
            current.next = new Node<>();
            current = current.next;
        }
        current.next = first;

        head = first;
        tail = first;
    }

    /** Додає елемент; якщо буфер повний - чекає, поки з'явиться місце. */
    public void put(T item) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (isFull()) {
                notFull.await();
            }
            tail.value = item;
            tail = tail.next;
            size++;
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    /** Видобуває елемент; якщо буфер порожній - чекає, поки з'являться дані. */
    public T take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (isEmpty()) {
                notEmpty.await();
            }
            T item = head.value;
            head.value = null;      // не тримаємо зайвих посилань
            head = head.next;
            size--;
            notFull.signal();
            return item;
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return size;
        } finally {
            lock.unlock();
        }
    }

    public int capacity() {
        return capacity;
    }

    // Викликати лише під lock
    private boolean isEmpty() {
        return head == tail;
    }

    private boolean isFull() {
        return tail.next == head;
    }
}
