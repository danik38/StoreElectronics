package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.EmployeeDto;
import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.presentation.controller.EmployeeController;
import com.electronics.app.presentation.controller.StoreController;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/** Раздел «Сотрудники». */
public class EmployeePanel extends BasePanel {

    private final EmployeeController controller;
    private final StoreController storeController;
    private List<EmployeeDto> employees = new ArrayList<>();

    public EmployeePanel(BackgroundRunner runner, DataChangeNotifier notifier,
                         EmployeeController controller, StoreController storeController) {
        super("Сотрудники", runner, notifier, "ФИО", "Должность", "Магазин");
        this.controller = controller;
        this.storeController = storeController;
        addButton("Добавить", AppTheme.COPPER, () -> openDialog(null));
        addButton("Изменить", AppTheme.GREEN_LIGHT, this::edit);
        addButton("Удалить", AppTheme.BEIGE_DARK, this::delete);
    }

    @Override
    protected void loadData() {
        runner.run(this, () -> {
            List<EmployeeDto> loaded = controller.getAll();
            SwingUtilities.invokeLater(() -> showEmployees(loaded));
        });
    }

    private void showEmployees(List<EmployeeDto> loaded) {
        employees = loaded;
        tableModel.setRowCount(0);
        for (EmployeeDto employee : employees) {
            tableModel.addRow(new Object[]{employee.fullName(), employee.position(), employee.storeName()});
        }
    }

    private void edit() {
        int row = getSelectedRow();
        if (row != -1) {
            openDialog(employees.get(row));
        }
    }

    private void delete() {
        int row = getSelectedRow();
        if (row != -1) {
            EmployeeDto employee = employees.get(row);
            confirmAndRun("Удалить сотрудника «" + employee.fullName() + "»?",
                    () -> controller.delete(employee.id()));
        }
    }

    // Окну нужен список магазинов, поэтому сначала загружаем его в фоне
    private void openDialog(EmployeeDto employee) {
        runner.run(this, () -> {
            List<StoreDto> stores = storeController.getAll();
            SwingUtilities.invokeLater(() -> {
                if (stores.isEmpty()) {
                    showMessage("Сначала добавьте магазин");
                } else {
                    new EmployeeDialog(this, runner, notifier, controller, employee, stores).showDialog();
                }
            });
        });
    }
}
