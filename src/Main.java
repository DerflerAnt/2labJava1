import java.util.Random;
import java.util.Scanner;

class ArrayMinFinder {
    private int[] array;
    private int minVal = Integer.MAX_VALUE;
    private int minIndex = -1;
    private final Object locker = new Object();
    private volatile int finishedThreads = 0;

    public ArrayMinFinder(int size) {
        array = new int[size];
        generateBaseArray();
    }

    private void generateBaseArray() {
        System.out.println("Генерація масиву (1 млрд елементів)...");
        Random rand = new Random();
        for (int i = 0; i < array.length; i++) {
            array[i] = rand.nextInt(1000000) + 1;
        }
    }

    public void placeSecretValue(int value) {
        Random rand = new Random();
        int pos = rand.nextInt(array.length);
        array[pos] = value;
        System.out.println("Число " + value + " сховано за індексом: " + pos);
    }

    public void runTest(int threadCount) {
        minVal = Integer.MAX_VALUE;
        minIndex = -1;
        finishedThreads = 0;

        long startTime = System.currentTimeMillis();

        int chunkSize = array.length / threadCount;

        for (int i = 0; i < threadCount; i++) {
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? array.length : (i + 1) * chunkSize;

            new Thread(() -> findMin(start, end)).start();
        }

        while (finishedThreads < threadCount) {
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        long endTime = System.currentTimeMillis();
        System.out.println(threadCount + " потоків: знайшов " + minVal + " за " + (endTime - startTime) + " мс");
    }

    private void findMin(int start, int end) {
        int localMin = Integer.MAX_VALUE;
        int localMinIndex = -1;

        for (int i = start; i < end; i++) {
            if (array[i] < localMin) {
                localMin = array[i];
                localMinIndex = i;
            }
        }

        synchronized (locker) {
            if (localMin < minVal) {
                minVal = localMin;
                minIndex = localMinIndex;
            }
            finishedThreads++;
        }
    }
}

public class Main {
    public static void main(String[] args) {
        // 1 мільярд елементів вимагає багато пам'яті (запуск з параметром -Xmx4g)
        ArrayMinFinder finder = new ArrayMinFinder(1000000000);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Введіть мінімальне число (наприклад, -500): ");
        int secret = scanner.nextInt();

        finder.placeSecretValue(secret);
        System.out.println("\nПочинаємо тестування швидкості:");

        finder.runTest(1);
        finder.runTest(2);
        finder.runTest(4);
        finder.runTest(8);
        finder.runTest(16);

        System.out.println("\nТестування завершено.");
    }
}