import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Task4BankSystem {

    static class BankAccount {
        private int balance;

        BankAccount(int initial) {
            this.balance = initial;
        }

        public synchronized void deposit(int amount) {
            balance += amount;
        }

        public synchronized boolean withdraw(int amount) {
            if (amount <= balance) {
                balance -= amount;
                return true;
            }
            return false;
        }

        public synchronized int getBalance() {
            return balance;
        }
    }

    static class Client implements Runnable {
        private final String name;
        private final BankAccount account;
        private final int operations;
        private final AtomicInteger totalDeposited;
        private final AtomicInteger totalWithdrawn;
        private final Random random = new Random();

        Client(String name, BankAccount account, int operations,
               AtomicInteger totalDeposited, AtomicInteger totalWithdrawn) {
            this.name = name;
            this.account = account;
            this.operations = operations;
            this.totalDeposited = totalDeposited;
            this.totalWithdrawn = totalWithdrawn;
        }

        public void run() {
            for (int i = 0; i < operations; i++) {
                int amount = random.nextInt(500) + 1;
                if (random.nextBoolean()) {
                    account.deposit(amount);
                    totalDeposited.addAndGet(amount);
                    System.out.println(name + " deposited " + amount);
                } else if (account.withdraw(amount)) {
                    totalWithdrawn.addAndGet(amount);
                    System.out.println(name + " withdrew " + amount);
                } else {
                    System.out.println(name + " failed to withdraw " + amount + " (insufficient funds)");
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int initialBalance = 1000;
        int clientCount = 5;
        int opsPerClient = 20;

        BankAccount account = new BankAccount(initialBalance);
        AtomicInteger totalDeposited = new AtomicInteger(0);
        AtomicInteger totalWithdrawn = new AtomicInteger(0);

        Thread[] clients = new Thread[clientCount];
        for (int i = 0; i < clientCount; i++) {
            clients[i] = new Thread(
                    new Client("Client-" + (i + 1), account, opsPerClient, totalDeposited, totalWithdrawn));
            clients[i].start();
        }
        for (Thread t : clients) {
            t.join();
        }

        int expected = initialBalance + totalDeposited.get() - totalWithdrawn.get();

        System.out.println();
        System.out.println("Initial balance : " + initialBalance);
        System.out.println("Total deposited : " + totalDeposited.get());
        System.out.println("Total withdrawn : " + totalWithdrawn.get());
        System.out.println("Expected balance: " + expected);
        System.out.println("Actual balance  : " + account.getBalance());
        System.out.println(expected == account.getBalance() ? "RESULT: CORRECT" : "RESULT: MISMATCH");
    }
}