import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Task3ConcurrentDataStructures {

    static final List<String> sharedList = new CopyOnWriteArrayList<>();
    static final Map<String, Integer> sharedMap = new ConcurrentHashMap<>();

    static class Writer implements Runnable {
        private final int id;

        Writer(int id) {
            this.id = id;
        }

        public void run() {
            for (int i = 1; i <= 5; i++) {
                String item = "Writer" + id + "-Item" + i;
                sharedList.add(item);
                sharedMap.merge("totalWrites", 1, Integer::sum);
                sharedMap.put(item, i);
                pause(50);
            }
        }
    }

    static class Reader implements Runnable {
        private final int id;

        Reader(int id) {
            this.id = id;
        }

        public void run() {
            for (int i = 1; i <= 5; i++) {
                System.out.println("Reader" + id + " sees list size = " + sharedList.size()
                        + ", map size = " + sharedMap.size());
                for (String s : sharedList) {
                    // safe iteration even while writers modify the list
                }
                pause(60);
            }
        }
    }

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[6];
        for (int i = 0; i < 3; i++) {
            threads[i] = new Thread(new Writer(i + 1));
            threads[i + 3] = new Thread(new Reader(i + 1));
        }

        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }

        System.out.println();
        System.out.println("Final list size: " + sharedList.size() + " (expected 15)");
        System.out.println("Total writes   : " + sharedMap.get("totalWrites") + " (expected 15)");
        System.out.println("Final map size : " + sharedMap.size() + " (expected 16)");
    }
}