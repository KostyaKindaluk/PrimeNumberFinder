import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;


public class PrimeFinderCallable implements Callable<List<Integer>>
{
    private final int start;
    private final int end;
    private final int threadId;


    public PrimeFinderCallable(int start, int end, int threadId)
    {
        this.start = start;
        this.end = end;
        this.threadId = threadId;
    }

    //Метод для запуску потоком
    @Override
    public List<Integer> call() throws Exception
    {
        List<Integer> primes = new ArrayList<>();

        System.out.println("→ Потік " + threadId + " розпочав обробку діапазону [" + start + " - " + end + "]");

        for (int num = start; num <= end; num++)
        {
            if (isPrime(num))
            {
                primes.add(num);
            }
        }

        System.out.println("← Потік " + threadId + " завершив обробку. Знайдено: " + primes.size() + " простих чисел");

        return primes;
    }
    
    private boolean isPrime(int n)
    {
        if (n <= 1) return false;
        if (n <= 3) return true;
        if (n % 2 == 0 || n % 3 == 0) return false;

        for (int i = 5; i * i <= n; i += 6)
        {
            if (n % i == 0 || n % (i + 2) == 0)
            {
                return false;
            }
        }

        return true;
    }
}