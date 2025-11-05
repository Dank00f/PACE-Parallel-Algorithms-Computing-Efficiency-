import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class Lab6Variant6 {

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("ЛР 6. Синхронизация потоков: CountDownLatch + CyclicBarrier (Java)");
        System.out.print("Введите длину массивов N: ");
        int N = Integer.parseInt(br.readLine().trim());
        if (N <= 0) {
            System.out.println("N должно быть положительным целым числом.");
            return;
        }

        System.out.print("Введите число потоков T (например, 4): ");
        String tStr = br.readLine();
        int T = (tStr == null || tStr.isBlank()) ? 4 : Integer.parseInt(tStr.trim());
        if (T <= 0) {
            System.out.println("T должно быть положительным целым числом.");
            return;
        }

        // Данные
        int[] a = new int[N];
        int[] b = new int[N];
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < N; i++) {
            a[i] = rnd.nextInt(-1000, 1001);
            b[i] = rnd.nextInt(-1000, 1001);
        }

        // Разбиение диапазона [0..N) на T кусков
        int chunk = (N + T - 1) / T;

        // Локальные результаты потоков
        final long[] localDot = new long[T];                 // частичная сумма скалярного произведения
        final int[]  localMaxProd = new int[T];              // локальный максимум a[i]*b[i]
        final long[] localCntDiv6 = new long[T];             // сколько пар кратны 6
        Arrays.fill(localMaxProd, Integer.MIN_VALUE);

        // Глобальные «коробочки» для barrier action
        final long[] totalDotBox = new long[1];
        final int[]  maxProdBox  = new int[1];
        final long[] cntDiv6Box  = new long[1];

        // Флаг, что barrier-action уже агрегировал результаты
        AtomicBoolean aggregated = new AtomicBoolean(false);

        // Барьер: когда все потоки закончат локальные расчёты, один из них выполнит суммирование
        CyclicBarrier barrier = new CyclicBarrier(T, () -> {
            long total = 0L;
            int maxP = Integer.MIN_VALUE;
            long cnt6 = 0L;
            for (int i = 0; i < T; i++) {
                total += localDot[i];
                cnt6  += localCntDiv6[i];
                if (localMaxProd[i] > maxP) maxP = localMaxProd[i];
            }
            totalDotBox[0] = total;
            maxProdBox[0]  = maxP;
            cntDiv6Box[0]  = cnt6;
            aggregated.set(true);
            System.out.println("\n== Барьер достигнут: агрегированы частичные результаты ==");
        });

        // Latch для одновременного старта и ожидания завершения
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate  = new CountDownLatch(T);

        // Пул потоков
        ExecutorService pool = Executors.newFixedThreadPool(T);

        long t0 = System.nanoTime();

        // Запускаем T задач
        for (int w = 0; w < T; w++) {
            final int workerId = w;
            final int from = workerId * chunk;
            final int to   = Math.min(N, from + chunk);

            pool.submit(() -> {
                try {
                    startGate.await(); // ждём общего старта

                    long dot = 0L;
                    int  maxP = Integer.MIN_VALUE;
                    long cnt6 = 0L;

                    // Локальный проход по своему диапазону
                    for (int i = from; i < to; i++) {
                        int prod = a[i] * b[i];
                        dot += prod;
                        if (prod > maxP) maxP = prod;
                        // «кратно 6» для пары: оба числа кратны 6 или попарный прод кратен 6 — выберем по условию варианта:
                        // вариант 6: считаем пары, где ОБА элемента кратны 3 (эквивалентно prod % 3 == 0) и хотя бы одно кратно 2
                        // проще: (a[i] % 6 == 0) && (b[i] % 6 == 0) — строгая кратность 6 для обоих
                        if ((a[i] % 6 == 0) && (b[i] % 6 == 0)) cnt6++;
                    }

                    localDot[workerId]    = dot;
                    localMaxProd[workerId]= maxP;
                    localCntDiv6[workerId]= cnt6;

                    // Ждём остальных на барьере — один выполнит агрегирование
                    barrier.await();

                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                } catch (BrokenBarrierException bbe) {
                    // Если барьер сломан, просто выходим
                } finally {
                    doneGate.countDown();
                }
            });
        }

        // Одновременный старт
        startGate.countDown();

        // Пока ждём завершения — можно печатать прогресс
        while (!doneGate.await(120, TimeUnit.MILLISECONDS)) {
            // Оценим прогресс грубо: сколько локальных сумм уже посчитано (ненулевые для непустых диапазонов)
            int finished = 0;
            for (int i = 0; i < T; i++) {
                // считаем законченным, если поток заполнил локальный максимум (для пустых чанков там MIN_VALUE навсегда)
                if (localMaxProd[i] != Integer.MIN_VALUE) finished++;
            }
            int pct = (int) (finished * 100.0 / T);
            System.out.printf("\r[main] прогресс: %3d%%", pct);
        }

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        pool.shutdown();

        // Печать результатов
        System.out.print("\r"); // убрать строку прогресса
        if (!aggregated.get()) {
            System.out.println("Внимание: агрегирование не произошло (барьер сломан?).");
        }

        System.out.println("== Итоги ==");
        System.out.println("Скалярное произведение a·b = " + totalDotBox[0]);
        System.out.println("Максимальный попарный продукт = " + maxProdBox[0]);
        System.out.println("Пар, где оба элемента кратны 6 = " + cntDiv6Box[0]);
        System.out.println("Время выполнения: " + elapsedMs + " мс");

        // (Необязательно) быстрая верификация на одном потоке для небольших N
        if (N <= 200_000) {
            long checkDot = 0L;
            int  checkMax = Integer.MIN_VALUE;
            long checkCnt = 0L;
            for (int i = 0; i < N; i++) {
                int p = a[i]*b[i];
                checkDot += p;
                if (p > checkMax) checkMax = p;
                if ((a[i] % 6 == 0) && (b[i] % 6 == 0)) checkCnt++;
            }
            boolean ok = (checkDot == totalDotBox[0]) &&
                    (checkMax == maxProdBox[0]) &&
                    (checkCnt == cntDiv6Box[0]);
            System.out.println("Проверка (однопоточно): " + (ok ? "OK" : "НЕ СОВПАДАЕТ"));
        }

        System.out.println("\nГотово.");
    }
}
