import java.util.Scanner;


public class Main
{
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Програма пошуку простих чисел ===");
        System.out.println("Доступно процесорів: " + Runtime.getRuntime().availableProcessors());

        //Вибір кількості потоків
        int threadCount = Math.min(Runtime.getRuntime().availableProcessors(), 10);
        System.out.println("Буде створено потоків: " + threadCount);

        System.out.print("\nВведіть максимальне число N (від 2 до 1000000): ");
        int n = scanner.nextInt();

        if (n < 2 || n > 1000000)
        {
            System.out.println("Число повинно бути в діапазоні від 2 до 1000000");
            scanner.close();
            return;
        }

        System.out.println("\nПочинаємо обчислення...\n");

        //Знаходження простих чисел
        PrimeNumberProcessor processor = new PrimeNumberProcessor(threadCount);
        processor.findPrimes(n);

        scanner.close();
    }
}