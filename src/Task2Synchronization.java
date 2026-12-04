public class Task2Synchronization {

    static class Counter {
        private int count = 0;

        public synchronized void increment() {
            count++;
        }

        public int getCount() {
            return count;
        }
    }

    static class UnsafeCounter {
        private int count = 0;

        public void increment() {
            count++;
        }

        public int getCount() {
            return count;
        }
    }

    static class Worker implements Runnable {
        private final Counter counter;
        private final UnsafeCounter unsafe;
        private final int times;

        Worker(Counter counter, UnsafeCounter unsafe, int times) {
            this.counter = counter;
            this.unsafe = unsafe;
            this.times = times;
        }

        public void run() {
            for (int i = 0; i < times; i++) {
                counter.increment();
                unsafe.increment();
            }
        }
    }

    static void runTest(int times) throws InterruptedException {
        Counter counter = new Counter();
        UnsafeCounter unsafe = new UnsafeCounter();

        Thread[] threads = new Thread[3];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(new Worker(counter, unsafe, times), "Worker-" + (i + 1));
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        System.out.println("Increments per thread: " + times);
        System.out.println("Synchronized counter : " + counter.getCount());
        System.out.println("Unsynchronized counter: " + unsafe.getCount());
        System.out.println();
    }

    public static void main(String[] args) throws InterruptedException {
        runTest(100);
        runTest(100000);
    }
}