import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;


public class PrimeNumberProcessor
{
    private final int threadCount;
    private final ExecutorService executorService;
    private final CopyOnWriteArrayList<Integer> allPrimes;


    public PrimeNumberProcessor(int threadCount)
    {
        //Створення пулу потоків
        this.threadCount = threadCount;
        this.executorService = Executors.newFixedThreadPool(threadCount);
        this.allPrimes = new CopyOnWriteArrayList<>();
    }

    //Пошук простих чисел за допомогою PrimeFinderCallable та FixedThreadPool
    public void findPrimes(int maxNumber)
    {
        long startTime = System.currentTimeMillis();

        List<Future<List<Integer>>> futures = new ArrayList<>();
        int rangeSize = (maxNumber + threadCount - 1) / threadCount;

        for (int i = 0; i < threadCount; i++)
        {
            int start = i * rangeSize + 2;
            int end = Math.min((i + 1) * rangeSize + 1, maxNumber);

            if (start > maxNumber) break;

            PrimeFinderCallable callable = new PrimeFinderCallable(start, end, i + 1);
            Future<List<Integer>> future = executorService.submit(callable);
            futures.add(future);

            System.out.println("Потік " + (i + 1) + " обробляє діапазон [" + start + " - " + end + "]");
        }

        System.out.println("\nОчікування результатів...\n");

        //Очікування результату роботи потоків
        for (int i = 0; i < futures.size(); i++)
        {
            Future<List<Integer>> future = futures.get(i);

            try
            {
                while (!future.isDone())
                {
                    if (future.isCancelled())
                    {
                        System.out.println("Потік " + (i + 1) + " був скасований!");
                        continue;
                    }
                    Thread.sleep(100);
                }

                if (!future.isCancelled())
                {
                    List<Integer> primes = future.get();
                    allPrimes.addAll(primes);
                    System.out.println("Потік " + (i + 1) + " завершив роботу. Знайдено простих чисел: " + primes.size());
                }

            }
            catch (InterruptedException e)
            {
                System.err.println("Потік " + (i + 1) + " був перерваний: " + e.getMessage());
                Thread.currentThread().interrupt();
            }
            catch (ExecutionException e)
            {
                System.err.println("Помилка виконання потоку " + (i + 1) + ": " + e.getMessage());
            }
        }

        executorService.shutdown();

        try
        {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS))
            {
                executorService.shutdownNow();
            }
        }
        catch (InterruptedException e)
        {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        //Вивід результатів пошуку
        displayResults();

        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        System.out.println("\n" + "=".repeat(50));
        System.out.println("Час виконання програми: " + executionTime + " мс");
    }

    private void displayResults()
    {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("РЕЗУЛЬТАТИ");
        System.out.println("=".repeat(50));
        System.out.println("Всього знайдено простих чисел: " + allPrimes.size());

        if (allPrimes.size() <= 100)
        {
            System.out.println("\nСписок всіх простих чисел:");
            for (int i = 0; i < allPrimes.size(); i++)
            {
                System.out.print(allPrimes.get(i));
                if (i < allPrimes.size() - 1)
                {
                    System.out.print(", ");
                }
                if ((i + 1) % 10 == 0)
                {
                    System.out.println();
                }
            }
            System.out.println();
        }
        else
        {
            System.out.println("\nПерші 50 простих чисел:");
            for (int i = 0; i < 50; i++)
            {
                System.out.print(allPrimes.get(i));
                if (i < 49)
                {
                    System.out.print(", ");
                }
                if ((i + 1) % 10 == 0)
                {
                    System.out.println();
                }
            }
            System.out.println("\n...");
            System.out.println("\nОстанні 50 простих чисел:");
            for (int i = allPrimes.size() - 50; i < allPrimes.size(); i++)
            {
                System.out.print(allPrimes.get(i));
                if (i < allPrimes.size() - 1)
                {
                    System.out.print(", ");
                }
                if ((i - allPrimes.size() + 50 + 1) % 10 == 0)
                {
                    System.out.println();
                }
            }
            System.out.println();
        }
    }
}