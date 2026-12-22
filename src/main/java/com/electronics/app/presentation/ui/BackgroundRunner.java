package com.electronics.app.presentation.ui;

import com.electronics.app.domain.exception.AppException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * МНОГОПОТОЧНОСТЬ. Все обращения к базе идут через этот класс.
 * Запрос выполняет поток из пула, поэтому окно не зависает,
 * а менять компоненты Swing можно только в потоке интерфейса (EDT) через invokeLater.
 */
public class BackgroundRunner {

    // До 4 задач одновременно, остальные ждут в очереди
    private final ExecutorService pool = Executors.newFixedThreadPool(4);

    // Поле меняется только в потоке интерфейса, поэтому synchronized не нужен
    private boolean errorShown = false;

    public void run(Component parent, UiTask task) {
        run(parent, task, () -> { });
    }

    // onError выполнится, если задача упала (например, снова включить кнопку)
    public void run(Component parent, UiTask task, Runnable onError) {
        pool.submit(() -> {
            try {
                task.execute();
            } catch (AppException e) {
                // ПОЛИМОРФИЗМ: сюда приходит любое наше исключение, текст у каждого свой
                showError(parent, e.getMessage(), onError);
            } catch (RuntimeException e) {
                e.printStackTrace();
                showError(parent, "Непредвиденная ошибка: " + e, onError);
            }
        });
    }

    public void shutdown() {
        pool.shutdown(); // новые задачи не берём, начатые доделываем
    }

    private void showError(Component parent, String message, Runnable onError) {
        SwingUtilities.invokeLater(() -> {
            onError.run();
            // Если пропала база, упадут сразу все загрузки. Хватит одного окна с ошибкой
            if (!errorShown) {
                errorShown = true;
                JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.WARNING_MESSAGE);
                errorShown = false;
            }
        });
    }
}
