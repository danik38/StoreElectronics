package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.presentation.controller.StoreController;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/** Раздел «Магазины». */
public class StorePanel extends BasePanel {

    private final StoreController controller;
    private List<StoreDto> stores = new ArrayList<>(); // то, что сейчас показано в таблице

    public StorePanel(BackgroundRunner runner, DataChangeNotifier notifier, StoreController controller) {
        super("Магазины", runner, notifier, "Название", "Город", "Адрес", "Сотрудников");
        this.controller = controller;
        addButton("Добавить", AppTheme.COPPER, () -> openDialog(null));
        addButton("Изменить", AppTheme.GREEN_LIGHT, this::edit);
        addButton("Удалить", AppTheme.BEIGE_DARK, this::delete);
    }

    @Override
    protected void loadData() {
        runner.run(this, () -> {
            List<StoreDto> loaded = controller.getAll();              // поток из пула
            SwingUtilities.invokeLater(() -> showStores(loaded));     // поток интерфейса
        });
    }

    private void showStores(List<StoreDto> loaded) {
        stores = loaded;
        tableModel.setRowCount(0);
        for (StoreDto store : stores) {
            tableModel.addRow(new Object[]{store.name(), store.city(), store.address(), store.employeeCount()});
        }
    }

    private void edit() {
        int row = getSelectedRow();
        if (row != -1) {
            openDialog(stores.get(row));
        }
    }

    private void delete() {
        int row = getSelectedRow();
        if (row != -1) {
            StoreDto store = stores.get(row);
            confirmAndRun("Удалить магазин «" + store.name() + "»?", () -> controller.delete(store.id()));
        }
    }

    private void openDialog(StoreDto store) {
        new StoreDialog(this, runner, notifier, controller, store).showDialog();
    }
}
