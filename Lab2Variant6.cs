using System;
using System.Linq;
using System.Text;
using System.Threading;
using System.Threading.Tasks;

namespace Lab2_Variant6
{
    class Program
    {
        static async Task Main(string[] args)
        {
            Console.OutputEncoding = Encoding.UTF8;
            Console.WriteLine("ЛР 2. Асинхронные делегаты и многопоточность — вариант 6");
            Console.Write("Введите размер массива (N): ");
            if (!int.TryParse(Console.ReadLine(), out int n) || n <= 0)
            {
                Console.WriteLine("N должно быть положительным целым числом.");
                return;
            }

            // Лямбда-делегат: принимает N и возвращает массив чисел, делящихся на 3
            Func<int, int[]> getDivisibleBy3 = (size) =>
            {
                var rnd = new Random();
                var data = new int[size];

                for (int i = 0; i < size; i++)
                {
                    data[i] = rnd.Next(-50, 51);
                    if (i % Math.Max(1, size / 50) == 0)
                        Thread.Sleep(2);
                }

                return data.Where(x => x % 3 == 0).ToArray();
            };

            Console.WriteLine("\nЗапуск асинхронного делегата через Task...");
            var start = DateTime.Now;

            // Асинхронный запуск через Task.Run
            var task = Task.Run(() => getDivisibleBy3(n));

            // Индикатор выполнения (главный поток не блокируется)
            int tick = 0;
            string frame = "";
            string[] frames = { "\r[   ]", "\r[.  ]", "\r[.. ]", "\r[...]" };

            while (!task.IsCompleted)
            {
                frame = frames[tick % frames.Length];
                Console.Write(frame);
                tick++;
                await Task.Delay(60);
            }

            int[] result = await task;
            var elapsed = DateTime.Now - start;

            Console.WriteLine("\rГотово.                   ");
            Console.WriteLine($"Элементов, кратных 3: {result.Length}");
            Console.WriteLine(result.Length > 0
                ? $"Первые элементы: {string.Join(", ", result.Take(20))}{(result.Length > 20 ? ", ..." : "")}"
                : "(подмножество пусто)");
            Console.WriteLine($"Время выполнения: {elapsed.TotalMilliseconds:F0} мс");

            Console.WriteLine("\nНажмите любую клавишу...");
            Console.ReadKey();
        }
    }
}
