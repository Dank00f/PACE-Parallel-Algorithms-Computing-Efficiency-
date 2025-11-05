import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Lab3Variant6 {

    private static final long TIMEOUT_MS = 2000;

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("ЛР 3. Ожидание завершения асинхронного метода с тайм-аутом (Java)");
        System.out.print("Введите размер массива (N): ");

        int n;
        try {
            n = Integer.parseInt(br.readLine().trim());
            if (n <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            System.out.println("N должно быть положительным целым числом.");
            return;
        }

        ExecutorService pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "worker");
            t.setDaemon(true);
            return t;
        });

        long startNs = System.nanoTime();

        // Асинхронная задача: генерирует массив и возвращает элементы, кратные 3
        Callable<int[]> job = new Callable<int[]>() {
            @Override
            public int[] call() {
                ThreadLocalRandom rnd = ThreadLocalRandom.current();
                int[] data = new int[n];
                for (int i = 0; i < n; i++) {
                    data[i] = rnd.nextInt(-50, 51);
                    if (i % Math.max(1, n / 50) == 0) {
                        try { Thread.sleep(2); } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
                int count = 0;
                for (int x : data) if (x % 3 == 0) count++;
                int[] out = new int[count];
                int j = 0;
                for (int x : data) if (x % 3 == 0) out[j++] = x;
                return out;
            }
        };

        Future<int[]> future = pool.submit(job);

        // Индикатор выполнения без лямбд и без захватов
        final String[] frames = {"[   ]", "[.  ]", "[.. ]", "[...]"};
        final int framesCount = frames.length;
        AtomicInteger frameIndex = new AtomicInteger(0);
        AtomicBoolean timedOut = new AtomicBoolean(false);

        int[] result = null;
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(TIMEOUT_MS);

        while (true) {
            if (future.isDone()) break;
            long remainingNs = deadline - System.nanoTime();
            if (remainingNs <= 0) {
                timedOut.set(true);
                future.cancel(true);
                break;
            }
            int index = frameIndex.get();
            System.out.print("\r" + frames[index]);
            frameIndex.set((index + 1) % framesCount);
            try {
                Thread.sleep(80);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (!timedOut.get()) {
            try {
                result = future.get(0, TimeUnit.MILLISECONDS);
            } catch (TimeoutException te) {
                timedOut.set(true);
                future.cancel(true);
            }
        }

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
        System.out.print("\r");

        if (timedOut.get()) {
            System.out.println("Тайм-аут: задача не успела завершиться за " + TIMEOUT_MS + " мс.");
        } else {
            System.out.println("Готово за " + elapsedMs + " мс.");
            System.out.println("Элементов, кратных 3: " + result.length);
            if (result.length > 0) {
                int show = Math.min(20, result.length);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < show; i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(result[i]);
                }
                System.out.println("Первые элементы: " + sb.toString() + (result.length > 20 ? ", ..." : ""));
            } else {
                System.out.println("(подмножество пусто)");
            }
        }

        pool.shutdownNow();
    }
}
