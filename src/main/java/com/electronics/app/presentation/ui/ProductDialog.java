package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.ProductDto;
import com.electronics.app.presentation.controller.ProductController;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;

/** Окно добавления и изменения товара. */
public class ProductDialog extends FormDialog {

    private final ProductController controller;
    private final ProductDto product; // null, если добавляем новый
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField brandField = new JTextField(25);
    private final JTextField nameField = new JTextField();
    private final JTextField priceField = new JTextField();

    public ProductDialog(Component parent, BackgroundRunner runner, DataChangeNotifier notifier,
                         ProductController controller, ProductDto product) {
        super(parent, product == null ? "Новый товар" : "Изменение товара", runner, notifier);
        this.controller = controller;
        this.product = product;

        for (String category : controller.getCategories()) {
            categoryBox.addItem(category);
        }
        addField("Категория", categoryBox);
        addField("Бренд", brandField);
        addField("Название", nameField);
        addField("Цена, ₸", priceField);
        if (product != null) {
            categoryBox.setSelectedItem(product.category());
            brandField.setText(product.brand());
            nameField.setText(product.name());
            priceField.setText(String.valueOf(product.price()));
        }
    }

    @Override
    protected UiTask createSaveTask() {
        String category = (String) categoryBox.getSelectedItem();
        String name = nameField.getText();
        String brand = brandField.getText();
        String price = priceField.getText();
        if (product == null) {
            return () -> controller.add(category, name, brand, price);
        }
        return () -> controller.update(product.id(), category, name, brand, price);
    }
}
