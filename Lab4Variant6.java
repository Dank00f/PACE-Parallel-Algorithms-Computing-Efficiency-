import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

interface Callback {
    void onComplete(long[] result, long elapsedMs);
}

public class Lab4Variant6 {

    public static void main(String[] args) throws Exception {
        System.out.println("ЛР 4. Обратные асинхронные вызовы (Java)");
        System.out.print("Введите размер массива (N): ");
        long n = new java.util.Scanner(System.in).nextLong();

        ExecutorService pool = Executors.newSingleThreadExecutor();

        // --- 1. Реализация через отдельный класс callback ---
        Callback classicCallback = new Callback() {
            @Override
            public void onComplete(long[] result, long elapsedMs) {
                System.out.println("== Callback (через интерфейс) ==");
                System.out.println("Время: " + elapsedMs + " мс");
                System.out.println("Кратных 5 элементов: " + result.length);
                if (result.length > 0) {
                    int show = (int)Math.min(20, result.length);
                    System.out.print("Первые: ");
                    for (int i = 0; i < show; i++)
                        System.out.print(result[i] + (i < show - 1 ? ", " : ""));
                    System.out.println(result.length > 20 ? ", ..." : "");
                }
                System.out.println();
            }
        };

        runAsync(n, 5, classicCallback, pool);

        // --- 2. Реализация через лямбду ---
        runAsync(n, 7, (result, elapsedMs) -> {
            System.out.println("== Callback (лямбда) ==");
            System.out.println("Время: " + elapsedMs + " мс");
            System.out.println("Кратных 7 элементов: " + result.length);
            if (result.length > 0) {
                int show = (int)Math.min(20, result.length);
                System.out.print("Первые: ");
                for (int i = 0; i < show; i++)
                    System.out.print(result[i] + (i < show - 1 ? ", " : ""));
                System.out.println(result.length > 20 ? ", ..." : "");
            }
            System.out.println();
        }, pool);

        pool.shutdown();
    }

    // Асинхронный запуск задачи с callback
    static void runAsync(long n, int divisor, Callback cb, ExecutorService pool) {
        pool.submit(() -> {
            long start = System.nanoTime();
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            long[] data = new long[(int)n];
            for (int i = 0; i < n; i++) {
                data[i] = rnd.nextInt(-100, 101);
                if (i % Math.max(1, n / 100) == 0) {
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }

            // фильтрация
            int count = 0;
            for (long x : data) if (x % divisor == 0) count++;
            long[] out = new long[count];
            int j = 0;
            for (long x : data) if (x % divisor == 0) out[j++] = x;

            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

            cb.onComplete(out, elapsed);
        });
    }
}
