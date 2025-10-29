import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FileCopyExample {

    public static void main(String[] args) throws IOException, InterruptedException {
        // Путь к новой папке
        Path baseDir = Paths.get("C:", "temp_copy_folder");
        Files.createDirectories(baseDir); // Создаёт папку, если её нет

        // Определяем пути к файлам
        Path source1 = baseDir.resolve("source1.txt");
        Path source2 = baseDir.resolve("source2.txt");
        Path dest1Seq = baseDir.resolve("dest1_seq.txt");
        Path dest2Seq = baseDir.resolve("dest2_seq.txt");
        Path dest1Par = baseDir.resolve("dest1_par.txt");
        Path dest2Par = baseDir.resolve("dest2_par.txt");

        // Создаём тестовые файлы
        createTestFile(source1);
        createTestFile(source2);

        // Последовательное копирование
        long start = System.currentTimeMillis();
        Files.copy(source1, dest1Seq);
        Files.copy(source2, dest2Seq);
        long seqTime = System.currentTimeMillis() - start;
        System.out.println("Время последовательного копирования: " + seqTime + " мс");

        // Параллельное копирование
        start = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> {
            try {
                Files.copy(source1, dest1Par);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        executor.submit(() -> {
            try {
                Files.copy(source2, dest2Par);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        long parTime = System.currentTimeMillis() - start;
        System.out.println("Время параллельного копирования: " + parTime + " мс");
    }

    private static void createTestFile(Path path) throws IOException {
        if (!Files.exists(path)) {
            String content = "Тестовый файл для копирования.\n".repeat(1000);
            Files.write(path, content.getBytes());
        }
    }
}