public class Task1MultiThreading {

    static class NumberPrinter implements Runnable {
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("Number: " + i);
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    static class SquarePrinter extends Thread {
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("Square of " + i + ": " + (i * i));
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new Thread(new NumberPrinter(), "NumberThread");
        Thread t2 = new SquarePrinter();

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("Both threads finished.");
    }
}