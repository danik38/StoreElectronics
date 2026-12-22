package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.ProductDto;
import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.presentation.controller.StockController;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;
import java.util.List;

/** Окно, в котором товар впервые заносится в магазин. */
public class StockDialog extends FormDialog {

    private final StockController controller;
    private final JComboBox<StoreDto> storeBox = new JComboBox<>();
    private final JComboBox<ProductDto> productBox = new JComboBox<>();
    private final JTextField quantityField = new JTextField(25);

    public StockDialog(Component parent, BackgroundRunner runner, DataChangeNotifier notifier,
                       StockController controller, List<StoreDto> stores, List<ProductDto> products) {
        super(parent, "Товар в магазин", runner, notifier);
        this.controller = controller;
        for (StoreDto store : stores) {
            storeBox.addItem(store);
        }
        for (ProductDto product : products) {
            productBox.addItem(product);
        }
        addField("Магазин", storeBox);
        addField("Товар", productBox);
        addField("Количество", quantityField);
    }

    @Override
    protected UiTask createSaveTask() {
        StoreDto store = (StoreDto) storeBox.getSelectedItem();
        ProductDto product = (ProductDto) productBox.getSelectedItem();
        String quantity = quantityField.getText();
        return () -> controller.add(store.id(), product.id(), quantity);
    }
}
