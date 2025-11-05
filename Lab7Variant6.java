import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;

/**
 * ЛР 7. Типы потоков и управление ими — вариант 6 (Java)
 * Задача: найти количество вхождений заданного символа в строке,
 * используя пул потоков ExecutorService.
 */
public class Lab7Variant6 {

    static class CharCountTask implements Callable<Integer> {
        private final String part;
        private final char target;
        private final int id;
        private final int delayMs;

        CharCountTask(int id, String part, char target, int delayMs) {
            this.id = id;
            this.part = part;
            this.target = target;
            this.delayMs = delayMs;
        }

        @Override
        public Integer call() throws Exception {
            int count = 0;
            for (int i = 0; i < part.length(); i++) {
                if (part.charAt(i) == target) count++;
                // имитация «тяжёлой» работы
                if (i % 10 == 0) Thread.sleep(delayMs);
            }
            System.out.printf("[worker-%d] завершил: найдено %d символов '%c' в части длиной %d%n",
                    id, count, target, part.length());
            return count;
        }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("ЛР 7. Типы потоков и управление ими — вариант 6 (Java)");
        System.out.print("Введите строку: ");
        String input = br.readLine();

        if (input == null || input.isEmpty()) {
            System.out.println("Пустая строка — завершение.");
            return;
        }

        System.out.print("Введите символ для поиска: ");
        String s = br.readLine();
        if (s == null || s.isEmpty()) {
            System.out.println("Символ не указан.");
            return;
        }
        char target = s.charAt(0);

        System.out.print("Введите число потоков (например, 4): ");
        int T = Integer.parseInt(br.readLine().trim());
        if (T <= 0) T = 1;

        System.out.print("Введите задержку в миллисекундах (например, 20): ");
        int delay = Integer.parseInt(br.readLine().trim());

        // Разбиваем строку на части
        int len = input.length();
        int chunk = (len + T - 1) / T;
        List<Future<Integer>> futures = new ArrayList<>();

        ExecutorService pool = Executors.newFixedThreadPool(T);
        long start = System.currentTimeMillis();

        for (int i = 0; i < T; i++) {
            int from = i * chunk;
            int to = Math.min(len, from + chunk);
            if (from >= to) break;
            String part = input.substring(from, to);
            futures.add(pool.submit(new CharCountTask(i + 1, part, target, delay)));
        }

        int total = 0;
        for (Future<Integer> f : futures) {
            total += f.get();
        }

        long elapsed = System.currentTimeMillis() - start;
        pool.shutdown();

        System.out.printf("\n== Итоги ==%n");
        System.out.printf("Общая длина строки: %d символов%n", len);
        System.out.printf("Количество потоков: %d%n", T);
        System.out.printf("Найдено символов '%c': %d%n", target, total);
        System.out.printf("Время выполнения: %d мс%n", elapsed);
        System.out.println("\nГотово.");
    }
}
