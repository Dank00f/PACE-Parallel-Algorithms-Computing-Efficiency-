import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * ЛР 5. Применение класса Thread — вариант 6 (Java)
 * Задача: метод расчёта модуля случайного вектора.
 */
public class Lab5Variant6 {

    // Рабочий поток: считает модуль (евклидову норму) собственного случайного вектора длины size
    static class VectorNormWorker extends Thread {
        private final int id;
        private final int size;
        private volatile int progress;     // 0..100 (для наглядности)
        private volatile double result;    // найденный модуль

        VectorNormWorker(int id, int size) {
            super("worker-" + id);
            this.id = id;
            this.size = size;
            this.progress = 0;
            this.result = Double.NaN;
        }

        public double getResult() { return result; }
        public int getProgress() { return progress; }

        @Override
        public void run() {
            ThreadLocalRandom rnd = ThreadLocalRandom.current();

            long sumSq = 0L;
            // Шаг прогресса так, чтобы обновлять примерно 50 раз или по каждому элементу для коротких векторов
            int step = Math.max(1, size / 50);

            System.out.printf("[%-10s] start: N=%d%n", getName(), size);

            for (int i = 0; i < size; i++) {
                int x = rnd.nextInt(-50, 51);   // [-50; 50]
                sumSq += (long) x * x;

                if (i % step == 0 || i == size - 1) {
                    progress = (int) ((i + 1L) * 100 / size);
                    System.out.printf("\r[%-10s] progress: %3d%%", getName(), progress);
                    // Имитация «нетривиальной» работы, чтобы прогресс был заметен
                    try { Thread.sleep(5); } catch (InterruptedException ie) { interrupt(); break; }
                }
            }
            result = Math.sqrt(sumSq);
            System.out.printf("\r[%-10s] done. norm = %.4f%n", getName(), result);
        }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("ЛР 5. Применение класса Thread — вариант 6 (Java)");
        System.out.print("Введите размер вектора N: ");
        int n;
        try {
            n = Integer.parseInt(br.readLine().trim());
            if (n <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            System.out.println("N должно быть положительным целым числом.");
            return;
        }

        System.out.print("Введите число потоков T (например, 4): ");
        int t;
        try {
            String line = br.readLine();
            t = (line == null || line.isBlank()) ? 4 : Integer.parseInt(line.trim());
            if (t <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            System.out.println("T должно быть положительным целым числом.");
            return;
        }

        // Создаём и запускаем массив потоков; каждый считает модуль СВОЕГО случайного вектора длины N
        VectorNormWorker[] workers = new VectorNormWorker[t];
        long start = System.currentTimeMillis();

        for (int i = 0; i < t; i++) {
            workers[i] = new VectorNormWorker(i + 1, n);
            workers[i].start();
        }

        // Мониторинг: периодически показываем суммарный прогресс по всем потокам
        boolean anyAlive;
        do {
            anyAlive = false;
            int sumProgress = 0;
            for (VectorNormWorker w : workers) {
                if (w.isAlive()) anyAlive = true;
                sumProgress += w.getProgress();
            }
            int avgProgress = sumProgress / t;
            System.out.printf("\r[main      ] average progress: %3d%%", avgProgress);
            try { Thread.sleep(120); } catch (InterruptedException ignored) { }
        } while (anyAlive);

        // Гарантируем завершение (join) и собираем результаты
        double max = Double.NEGATIVE_INFINITY, min = Double.POSITIVE_INFINITY, sum = 0.0;
        System.out.println();
        for (VectorNormWorker w : workers) {
            w.join();
            double r = w.getResult();
            sum += r;
            max = Math.max(max, r);
            min = Math.min(min, r);
        }

        long elapsed = System.currentTimeMillis() - start;

        // Сводка
        System.out.println("\n== Итоги ==");
        for (int i = 0; i < t; i++) {
            System.out.printf("Поток %-10s -> ||v|| = %.4f%n", workers[i].getName(), workers[i].getResult());
        }
        System.out.printf("min = %.4f, max = %.4f, avg = %.4f%n", min, max, sum / t);
        System.out.printf("Время выполнения: %d мс%n", elapsed);

        System.out.println("\nГотово.");
    }
}
