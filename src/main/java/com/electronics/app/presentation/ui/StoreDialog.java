package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.presentation.controller.StoreController;

import javax.swing.JTextField;
import java.awt.Component;

/** Окно добавления и изменения магазина. */
public class StoreDialog extends FormDialog {

    private final StoreController controller;
    private final StoreDto store; // null, если добавляем новый
    private final JTextField nameField = new JTextField(25);
    private final JTextField cityField = new JTextField();
    private final JTextField addressField = new JTextField();

    public StoreDialog(Component parent, BackgroundRunner runner, DataChangeNotifier notifier,
                       StoreController controller, StoreDto store) {
        super(parent, store == null ? "Новый магазин" : "Изменение магазина", runner, notifier);
        this.controller = controller;
        this.store = store;

        addField("Название", nameField);
        addField("Город", cityField);
        addField("Адрес", addressField);
        if (store != null) {
            nameField.setText(store.name());
            cityField.setText(store.city());
            addressField.setText(store.address());
        }
    }

    @Override
    protected UiTask createSaveTask() {
        String name = nameField.getText();
        String city = cityField.getText();
        String address = addressField.getText();
        if (store == null) {
            return () -> controller.add(name, city, address);
        }
        return () -> controller.update(store.id(), name, city, address);
    }
}
