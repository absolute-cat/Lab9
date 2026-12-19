package task1;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Тест методу Bank.transfer(): тисячі потоків одночасно переказують
 * випадкові суми між випадковими рахунками. Сума грошей у банку
 * до і після повинна збігатися.
 */
public class BankTest {

    private static final int ACCOUNTS_COUNT = 100;
    private static final int MAX_INITIAL_BALANCE = 10_000;
    private static final int THREADS_COUNT = 5_000;
    private static final int MAX_TRANSFER = 5_000;

    public static void main(String[] args) throws InterruptedException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 1. Створюємо рахунки з випадковою кількістю грошей
        Account[] accounts = new Account[ACCOUNTS_COUNT];
        for (int i = 0; i < ACCOUNTS_COUNT; i++) {
            accounts[i] = new Account(i, random.nextInt(MAX_INITIAL_BALANCE + 1));
        }
        Bank bank = new Bank();

        // 2. Сума грошей до переказів
        long before = bank.totalMoney(accounts);
        out.println("Кількість рахунків:        " + ACCOUNTS_COUNT);
        out.println("Кількість потоків:         " + THREADS_COUNT);
        out.println("Сума грошей ДО переказів:  " + before);

        // 3. Запускаємо потоки; latch змушує всі стартувати одночасно
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREADS_COUNT);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < THREADS_COUNT; i++) {
            Thread t = new Thread(() -> {
                try {
                    startSignal.await();
                    ThreadLocalRandom r = ThreadLocalRandom.current();
                    Account from = accounts[r.nextInt(ACCOUNTS_COUNT)];
                    Account to = accounts[r.nextInt(ACCOUNTS_COUNT)];
                    int amount = r.nextInt(MAX_TRANSFER + 1);
                    if (bank.transfer(from, to, amount)) {
                        success.incrementAndGet();
                    } else {
                        rejected.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }, "transfer-" + i);
            threads.add(t);
            t.start();
        }

        long startTime = System.nanoTime();
        startSignal.countDown();
        done.await();                      // чекаємо завершення всіх переказів
        for (Thread t : threads) {
            t.join();
        }
        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

        // 4. Сума грошей після переказів
        long after = bank.totalMoney(accounts);
        boolean noNegative = true;
        for (Account a : accounts) {
            if (a.getBalance() < 0) {
                noNegative = false;
            }
        }

        out.println("Сума грошей ПІСЛЯ переказів: " + after);
        out.println("Успішних переказів:        " + success.get());
        out.println("Відхилено (мало коштів / той самий рахунок): " + rejected.get());
        out.println("Час виконання:             " + elapsedMs + " мс");
        out.println("Від'ємних балансів немає:  " + noNegative);
        out.println(before == after && noNegative
                ? "РЕЗУЛЬТАТ: сума збігається - тест пройдено."
                : "РЕЗУЛЬТАТ: ПОМИЛКА - сума не збігається!");
    }
}
