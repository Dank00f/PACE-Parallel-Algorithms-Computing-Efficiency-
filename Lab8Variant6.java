import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

/**
 * ЛР 8. Синхронизаторы потоков (Semaphore) — вариант 6 (Java)
 * Задача: ограниченный доступ к ресурсам (принтерам).
 */
public class Lab8Variant6 {

    // Класс, моделирующий задачу печати
    static class PrinterJob implements Runnable {
        private final int id;
        private final Semaphore semaphore;

        PrinterJob(int id, Semaphore semaphore) {
            this.id = id;
            this.semaphore = semaphore;
        }

        @Override
        public void run() {
            try {
                System.out.printf("[user-%d] ожидает доступ к принтеру...\n", id);
                semaphore.acquire(); // попытка занять ресурс
                System.out.printf("[user-%d] получил принтер ✅\n", id);

                // имитация времени печати
                int printTime = ThreadLocalRandom.current().nextInt(500, 2000);
                Thread.sleep(printTime);

                System.out.printf("[user-%d] завершил печать (%d мс) и освободил принтер.\n", id, printTime);
            } catch (InterruptedException e) {
                System.out.printf("[user-%d] печать прервана ❌\n", id);
            } finally {
                semaphore.release(); // освобождаем ресурс
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("ЛР 8. Синхронизаторы потоков — вариант 6 (Java)");
        System.out.println("Сценарий: 3 принтера, 8 пользователей.\n");

        final int USERS = 8;
        final int PRINTERS = 3;

        Semaphore semaphore = new Semaphore(PRINTERS); // 3 разрешения

        Thread[] threads = new Thread[USERS];
        long start = System.currentTimeMillis();

        for (int i = 0; i < USERS; i++) {
            threads[i] = new Thread(new PrinterJob(i + 1, semaphore), "user-" + (i + 1));
            threads[i].start();
        }

        for (Thread t : threads) {
            try {
                t.join(); // дожидаемся завершения всех
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("\n== Итог ==\nВсе пользователи завершили печать.\nОбщее время: %d мс\nГотово.\n", elapsed);
    }
}
