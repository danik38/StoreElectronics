package com.electronics.app.presentation.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Общий вид всех разделов: заголовок, кнопки и таблица.
 * Наследники добавляют свои кнопки и решают, какие данные загрузить.
 */
public abstract class BasePanel extends JPanel implements DataChangeListener {

    protected final BackgroundRunner runner;
    protected final DataChangeNotifier notifier;
    protected final ReadOnlyTableModel tableModel;
    protected final JTable table;

    private final String title;
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    protected BasePanel(String title, BackgroundRunner runner, DataChangeNotifier notifier, String... columns) {
        super(new BorderLayout(0, 16));
        this.title = title;
        this.runner = runner;
        this.notifier = notifier;
        this.tableModel = new ReadOnlyTableModel(columns);
        this.table = new JTable(tableModel);

        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        add(createHeader(), BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AppTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BEIGE_DARK));
        add(scroll, BorderLayout.CENTER);
    }

    /** Загрузить данные в фоне и показать их в таблице. У каждого раздела своя реализация. */
    protected abstract void loadData();

    @Override
    public void dataChanged() {
        loadData();
    }

    public String getTitle() {
        return title;
    }

    protected void addButton(String text, Color color, Runnable action) {
        JButton button = AppTheme.createButton(text, color);
        button.addActionListener(event -> action.run());
        buttons.add(button);
    }

    // Возвращает номер выбранной строки или -1, если ничего не выбрано
    protected int getSelectedRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Сначала выберите строку в таблице");
        }
        return row;
    }

    protected void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // Спросить подтверждение, выполнить действие в фоне и обновить все разделы
    protected void confirmAndRun(String question, UiTask task) {
        int answer = JOptionPane.showConfirmDialog(this, question, title, JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            runner.run(this, () -> {
                task.execute();
                SwingUtilities.invokeLater(() -> notifier.notifyListeners());
            });
        }
    }

    private JPanel createHeader() {
        JLabel label = new JLabel(title);
        label.setFont(AppTheme.font(Font.BOLD, 24));
        label.setForeground(AppTheme.GREEN);

        JPanel header = new JPanel(new BorderLayout());
        header.add(label, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);
        return header;
    }
}
