package com.electronics.app.presentation.ui;

import javax.swing.table.DefaultTableModel;

/** Таблица только для чтения: данные меняются через окна, а не прямо в ячейках. */
public class ReadOnlyTableModel extends DefaultTableModel {

    public ReadOnlyTableModel(String... columns) {
        super(columns, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
