import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * ЛР 9. Потокобезопасные коллекции — вариант 6 (Java)
 * Задача: ConcurrentLinkedQueue с потоками-производителями и потребителями.
 */
public class Lab9Variant6 {

    static class Producer implements Runnable {
        private final ConcurrentLinkedQueue<Integer> queue;
        private final int items;
        private final int id;

        Producer(int id, ConcurrentLinkedQueue<Integer> queue, int items) {
            this.id = id;
            this.queue = queue;
            this.items = items;
        }

        @Override
        public void run() {
            for (int i = 0; i < items; i++) {
                int val = ThreadLocalRandom.current().nextInt(100);
                queue.add(val);
                System.out.printf("[producer-%d] добавил %d (размер=%d)%n", id, val, queue.size());
                try {
                    Thread.sleep(ThreadLocalRandom.current().nextInt(30, 80));
                } catch (InterruptedException ignored) {}
            }
            System.out.printf("[producer-%d] завершил добавление.%n", id);
        }
    }

    static class Consumer implements Runnable {
        private final ConcurrentLinkedQueue<Integer> queue;
        private final int id;

        Consumer(int id, ConcurrentLinkedQueue<Integer> queue) {
            this.id = id;
            this.queue = queue;
        }

        @Override
        public void run() {
            while (true) {
                Integer val = queue.poll(); // забрать элемент
                if (val != null) {
                    System.out.printf("[consumer-%d] получил %d (размер=%d)%n", id, val, queue.size());
                    try {
                        Thread.sleep(ThreadLocalRandom.current().nextInt(50, 100));
                    } catch (InterruptedException ignored) {}
                } else {
                    // очередь пуста — ждём немного
                    try {
                        Thread.sleep(30);
                    } catch (InterruptedException ignored) {}
                }
                // критерий выхода: завершение работы (если очередь пуста и продюсеры закончили)
                if (Thread.interrupted()) break;
            }
            System.out.printf("[consumer-%d] завершил работу.%n", id);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("ЛР 9. Потокобезопасные коллекции — вариант 6 (Java)");
        System.out.println("Сценарий: ConcurrentLinkedQueue с 1 producer и 3 consumers.\n");

        ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();
        ExecutorService pool = Executors.newCachedThreadPool();

        Producer producer = new Producer(1, queue, 20);
        pool.submit(producer);

        for (int i = 1; i <= 3; i++) {
            pool.submit(new Consumer(i, queue));
        }

        // ждём завершения работы продюсера
        Thread.sleep(3000);
        pool.shutdownNow(); // прерываем потребителей
        pool.awaitTermination(2, TimeUnit.SECONDS);

        System.out.println("\n== Итог ==\nВсе потоки завершили работу. Размер очереди: " + queue.size());
        System.out.println("Готово.");
    }
}
