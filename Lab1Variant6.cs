using System;
using System.Text;
using System.Threading;

namespace Lab1_Variant6
{
    public delegate string MyDelegate(Action<int> callback, bool flag, char ch);

    class Program
    {
        static void Main()
        {
            Console.OutputEncoding = Encoding.UTF8;
            Console.WriteLine("ЛР 1. Применение делегатов — вариант 6\n");

            Action<int> printSquare = n => Console.Write($"{n * n} ");
            Action<int> printBracketed = n => Console.Write($"[{n}] ");

            static string ProcessSeries(Action<int> callback, bool flag, char ch)
            {
                var sb = new StringBuilder();
                if (flag)
                {
                    for (int i = 1; i <= 5; i++)
                    {
                        callback(i);
                        sb.Append(ch);
                    }
                }
                else
                {
                    Console.WriteLine("Флаг = false — пропускаем вызовы callback.");
                }
                return $" | Итоговая строка: \"{sb}\"";
            }

            static string PatternBuilder(Action<int> callback, bool upper, char ch)
            {
                for (int i = 1; i <= 3; i++) callback(i);
                char a = upper ? char.ToUpper(ch) : char.ToLower(ch);
                return $" | Паттерн: {new string(new[] { a, ch, a, ch, a })}";
            }

            Func<Action<int>, bool, char, string> f1 = ProcessSeries;
            Func<Action<int>, bool, char, string> f2 = PatternBuilder;

            Console.WriteLine("== Встроенный Func<Action<int>, bool, char, string> ==");
            Console.Write("Вызов f1(printSquare, true, '*'): ");
            string r1 = f1(printSquare, true, '*');
            Console.WriteLine(r1);

            Console.Write("Вызов f2(printBracketed, false, 'x'): ");
            string r2 = f2(printBracketed, false, 'x');
            Console.WriteLine(r2);

            MyDelegate d1 = ProcessSeries;
            MyDelegate d2 = PatternBuilder;

            Console.WriteLine("== Пользовательский делегат MyDelegate ==");
            Console.Write("Вызов d1(printBracketed, true, '#'): ");
            var r3 = d1(printBracketed, true, '#');
            Console.WriteLine(r3);

            Console.Write("Вызов d2(printSquare, true, 'a'): ");
            var r4 = d2(printSquare, true, 'a');
            Console.WriteLine(r4);

            var thread = new Thread(() =>
            {
                Console.Write("Поток -> ");
                var rr = f1(n => Console.Write($"{n}+"), true, '.');
                Console.WriteLine(rr);
            });
            thread.Start();
            thread.Join();

            Console.WriteLine("\nГотово.");
        }
    }
}
