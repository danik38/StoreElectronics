package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.EmployeeDto;
import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.presentation.controller.EmployeeController;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;
import java.util.List;

/** Окно добавления и изменения сотрудника. */
public class EmployeeDialog extends FormDialog {

    private final EmployeeController controller;
    private final EmployeeDto employee; // null, если добавляем нового
    private final JTextField nameField = new JTextField(25);
    private final JTextField positionField = new JTextField();
    private final JComboBox<StoreDto> storeBox = new JComboBox<>();

    public EmployeeDialog(Component parent, BackgroundRunner runner, DataChangeNotifier notifier,
                          EmployeeController controller, EmployeeDto employee, List<StoreDto> stores) {
        super(parent, employee == null ? "Новый сотрудник" : "Изменение сотрудника", runner, notifier);
        this.controller = controller;
        this.employee = employee;

        addField("ФИО", nameField);
        addField("Должность", positionField);
        addField("Магазин", storeBox);
        if (employee != null) {
            nameField.setText(employee.fullName());
            positionField.setText(employee.position());
        }
        for (StoreDto store : stores) {
            storeBox.addItem(store);
            if (employee != null && employee.storeId() == store.id()) {
                storeBox.setSelectedItem(store);
            }
        }
    }

    @Override
    protected UiTask createSaveTask() {
        String fullName = nameField.getText();
        String position = positionField.getText();
        StoreDto store = (StoreDto) storeBox.getSelectedItem();
        if (employee == null) {
            return () -> controller.add(fullName, position, store.id());
        }
        return () -> controller.update(employee.id(), fullName, position, store.id());
    }
}
