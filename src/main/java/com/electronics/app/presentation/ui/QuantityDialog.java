package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.StockDto;
import com.electronics.app.presentation.controller.StockController;

import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Component;

/** Окно изменения количества товара в магазине. */
public class QuantityDialog extends FormDialog {

    private final StockController controller;
    private final StockDto stock;
    private final JTextField quantityField = new JTextField(20);

    public QuantityDialog(Component parent, BackgroundRunner runner, DataChangeNotifier notifier,
                          StockController controller, StockDto stock) {
        super(parent, "Изменение остатка", runner, notifier);
        this.controller = controller;
        this.stock = stock;
        addField("Магазин", new JLabel(stock.storeName()));
        addField("Товар", new JLabel(stock.productName()));
        addField("Количество", quantityField);
        quantityField.setText(String.valueOf(stock.quantity()));
    }

    @Override
    protected UiTask createSaveTask() {
        String quantity = quantityField.getText();
        return () -> controller.changeQuantity(stock.id(), quantity);
    }
}
