package com.electronics.app.presentation.ui;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

/** Ячейка таблицы с отступами, чтобы текст не прилипал к краям. */
public class PaddedCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focused, int row, int column) {
        // focused = false убирает рамку вокруг одной ячейки, выделяется вся строка
        super.getTableCellRendererComponent(table, value, selected, false, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        return this;
    }
}
