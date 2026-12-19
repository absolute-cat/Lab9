package task1;

/**
 * Банк з методом transfer(), який емулює конструкцію atomic.
 *
 * Щоб уникнути deadlock-ів, рахунки завжди блокуються у фіксованому
 * порядку - за зростанням id. Тоді два потоки, що переказують гроші
 * між одними й тими самими рахунками в протилежних напрямках
 * (A -> B та B -> A), захоплюють монітори в однаковій послідовності
 * і не можуть утворити циклічне очікування.
 */
public class Bank {

    /**
     * Атомарно переказує amount з рахунку from на рахунок to.
     *
     * @return true - переказ виконано; false - недостатньо коштів
     *         (або рахунки співпадають і переказ не потрібен)
     */
    public boolean transfer(Account from, Account to, int amount) {
        if (from == to) {
            return false;
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;

        synchronized (first) {
            synchronized (second) {
                if (!from.withdraw(amount)) {
                    return false;
                }
                to.deposit(amount);
                return true;
            }
        }
    }

    /** Сума грошей на всіх рахунках (виконується, коли переказів уже немає). */
    public long totalMoney(Account[] accounts) {
        long sum = 0;
        for (Account account : accounts) {
            sum += account.getBalance();
        }
        return sum;
    }
}
