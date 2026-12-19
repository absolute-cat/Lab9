package task1;

/**
 * Банківський рахунок. Усі методи, що змінюють або читають баланс,
 * синхронізовані на самому рахунку.
 */
public class Account {
    private final int id;
    private int balance;

    public Account(int id, int initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Початковий баланс не може бути від'ємним");
        }
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public synchronized int getBalance() {
        return balance;
    }

    /**
     * Знімає гроші з рахунку.
     *
     * @return true, якщо коштів достатньо і операцію виконано; false - інакше
     *         (баланс не може стати від'ємним)
     */
    public synchronized boolean withdraw(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Сума не може бути від'ємною");
        }
        if (balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }

    public synchronized void deposit(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Сума не може бути від'ємною");
        }
        balance += amount;
    }

    @Override
    public String toString() {
        return "Account#" + id + "[" + getBalance() + "]";
    }
}
