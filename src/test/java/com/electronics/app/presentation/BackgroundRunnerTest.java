package com.electronics.app.presentation;

import com.electronics.app.presentation.ui.BackgroundRunner;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Проверка многопоточности: задача идёт в другом потоке и не задерживает того, кто её запустил. */
class BackgroundRunnerTest {

    @Test
    void taskDoesNotBlockCaller() throws InterruptedException {
        BackgroundRunner runner = new BackgroundRunner();
        BlockingQueue<String> permission = new ArrayBlockingQueue<>(1);
        BlockingQueue<String> result = new ArrayBlockingQueue<>(1);

        runner.run(null, () -> {
            try {
                permission.take(); // «долгий запрос»: ждём разрешения закончить
                result.add(Thread.currentThread().getName());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // run() уже вернул управление, хотя задача ещё не закончилась
        assertNull(result.poll());

        permission.add("можно");
        String threadName = result.poll(5, TimeUnit.SECONDS);
        assertNotNull(threadName);
        assertNotEquals(Thread.currentThread().getName(), threadName);
        runner.shutdown();
    }

    @Test
    void severalTasksRunInParallel() throws InterruptedException {
        BackgroundRunner runner = new BackgroundRunner();
        BlockingQueue<String> first = new ArrayBlockingQueue<>(1);
        BlockingQueue<String> second = new ArrayBlockingQueue<>(1);
        BlockingQueue<String> done = new ArrayBlockingQueue<>(2);

        // Каждая задача ждёт сигнала от другой. По очереди они бы не закончились никогда
        runner.run(null, () -> exchange(first, second, done));
        runner.run(null, () -> exchange(second, first, done));

        assertEquals("готово", done.poll(5, TimeUnit.SECONDS));
        assertEquals("готово", done.poll(5, TimeUnit.SECONDS));
        runner.shutdown();
    }

    private void exchange(BlockingQueue<String> mine, BlockingQueue<String> other, BlockingQueue<String> done) {
        try {
            other.put("я запустился");
            mine.take();
            done.put("готово");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
