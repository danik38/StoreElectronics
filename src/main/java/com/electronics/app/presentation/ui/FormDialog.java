package com.electronics.app.presentation.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Общее окно с формой: поля, «Сохранить» и «Отмена».
 * Порядок сохранения одинаковый для всех, а что именно сохранять, решает наследник.
 */
public abstract class FormDialog extends JDialog {

    private final BackgroundRunner runner;
    private final DataChangeNotifier notifier;
    private final JPanel form = new JPanel(new GridBagLayout());
    private final JButton saveButton = AppTheme.createButton("Сохранить", AppTheme.COPPER);
    private int row = 0;

    protected FormDialog(Component parent, String title, BackgroundRunner runner, DataChangeNotifier notifier) {
        // Модальное окно: пока оно открыто, главное недоступно
        super(SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
        this.runner = runner;
        this.notifier = notifier;

        JButton cancelButton = AppTheme.createButton("Отмена", AppTheme.BEIGE_DARK);
        cancelButton.addActionListener(event -> dispose());
        saveButton.addActionListener(event -> save());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(cancelButton);
        buttons.add(saveButton);

        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 12));
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton); // Enter = Сохранить
    }

    /**
     * Прочитать поля и вернуть задачу сохранения. Поля читаем здесь, в потоке интерфейса,
     * а сама задача потом выполнится в фоне.
     */
    protected abstract UiTask createSaveTask();

    protected void addField(String label, JComponent field) {
        GridBagConstraints place = new GridBagConstraints();
        place.gridy = row++;
        place.insets = new Insets(6, 0, 6, 12);
        place.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(label), place);

        place.gridx = 1;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.insets = new Insets(6, 0, 6, 0);
        form.add(field, place);
    }

    // Компонент на всю ширину формы (таблица в окне продажи)
    protected void addWide(JComponent component) {
        GridBagConstraints place = new GridBagConstraints();
        place.gridy = row++;
        place.gridwidth = 2;
        place.weightx = 1;
        place.weighty = 1;
        place.fill = GridBagConstraints.BOTH;
        place.insets = new Insets(6, 0, 6, 0);
        form.add(component, place);
    }

    protected void showDialog() {
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void save() {
        UiTask saveTask = createSaveTask();
        saveButton.setEnabled(false); // защита от двойного нажатия
        runner.run(this, () -> {
            saveTask.execute();
            SwingUtilities.invokeLater(() -> {
                dispose();
                notifier.notifyListeners();
            });
        }, () -> saveButton.setEnabled(true)); // при ошибке окно остаётся, введённое не пропадает
    }
}
