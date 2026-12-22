package com.electronics.app.presentation.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/** Главное окно: слева меню разделов, справа выбранный раздел. */
public class MainFrame extends JFrame {

    private final JPanel content = new JPanel(new BorderLayout());
    private final List<JButton> menuButtons = new ArrayList<>();

    // ПОЛИМОРФИЗМ: окно работает со списком BasePanel и не знает, какие именно это разделы.
    // Новый раздел добавляется в Main, этот класс менять не нужно
    public MainFrame(List<BasePanel> panels, BackgroundRunner runner) {
        super("Сеть магазинов электроники");
        add(createMenu(panels), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        openPanel(panels.get(0), menuButtons.get(0));

        setSize(1200, 680);
        setMinimumSize(new Dimension(960, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                runner.shutdown(); // иначе потоки пула не дадут программе завершиться
            }
        });
    }

    private JPanel createMenu(List<BasePanel> panels) {
        JLabel title = new JLabel("<html>Сеть магазинов<br>электроники</html>");
        title.setForeground(AppTheme.BEIGE);
        title.setFont(AppTheme.font(Font.BOLD, 17));
        title.setBorder(BorderFactory.createEmptyBorder(22, 20, 22, 20));

        JPanel buttons = new JPanel(new GridLayout(0, 1));
        buttons.setBackground(AppTheme.GREEN);
        for (BasePanel panel : panels) {
            JButton button = AppTheme.createButton(panel.getTitle(), AppTheme.GREEN);
            button.setHorizontalAlignment(JButton.LEFT);
            button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
            button.addActionListener(event -> openPanel(panel, button));
            menuButtons.add(button);
            buttons.add(button);
        }

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppTheme.GREEN);
        top.add(title, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.CENTER);

        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(AppTheme.GREEN);
        menu.setPreferredSize(new Dimension(200, 0));
        menu.add(top, BorderLayout.NORTH);
        return menu;
    }

    private void openPanel(BasePanel panel, JButton selected) {
        content.removeAll();
        content.add(panel, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
        for (JButton button : menuButtons) {
            Color color = button == selected ? AppTheme.COPPER : AppTheme.GREEN;
            button.setBackground(color);
        }
    }
}
