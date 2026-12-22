package com.electronics.app.presentation.ui;

import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/** Цвета и шрифты программы. Чтобы сменить оформление, достаточно поправить этот класс. */
public class AppTheme extends DefaultMetalTheme {

    public static final Color GREEN = new Color(31, 61, 50);
    public static final Color GREEN_LIGHT = new Color(52, 90, 75);
    public static final Color COPPER = new Color(168, 92, 50);
    public static final Color BEIGE = new Color(246, 239, 227);
    public static final Color BEIGE_DARK = new Color(226, 213, 192);
    public static final Color SELECTION = new Color(240, 212, 186);
    public static final Color TEXT = new Color(43, 42, 38);

    private static final String FONT = "Segoe UI";

    public static void apply() throws UnsupportedLookAndFeelException {
        MetalLookAndFeel.setCurrentTheme(new AppTheme());
        UIManager.setLookAndFeel(new MetalLookAndFeel());
        UIManager.put("Button.gradient", null); // убирает блик на кнопках
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.okButtonText", "Понятно");
    }

    public static Font font(int style, int size) {
        return new Font(FONT, style, size);
    }

    public static JButton createButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(background == BEIGE_DARK ? TEXT : Color.WHITE);
        button.setFont(font(Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setBackground(Color.WHITE);
        table.setGridColor(BEIGE_DARK);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new PaddedCellRenderer());
        table.getTableHeader().setBackground(GREEN_LIGHT);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(font(Font.BOLD, 14));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setReorderingAllowed(false);
    }

    // Ниже цвета, которыми Metal сам рисует рамки, полосы прокрутки, списки и фон
    @Override
    protected ColorUIResource getPrimary1() {
        return new ColorUIResource(GREEN_LIGHT);
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return new ColorUIResource(SELECTION);
    }

    @Override
    protected ColorUIResource getPrimary3() {
        return new ColorUIResource(SELECTION);
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return new ColorUIResource(new Color(150, 138, 118));
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return new ColorUIResource(BEIGE_DARK);
    }

    @Override
    protected ColorUIResource getSecondary3() {
        return new ColorUIResource(BEIGE);
    }

    @Override
    public FontUIResource getControlTextFont() {
        return new FontUIResource(FONT, Font.PLAIN, 14);
    }

    @Override
    public FontUIResource getUserTextFont() {
        return new FontUIResource(FONT, Font.PLAIN, 14);
    }
}
