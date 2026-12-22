package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.ProductDto;
import com.electronics.app.presentation.controller.ProductController;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/** Раздел «Товары». */
public class ProductPanel extends BasePanel {

    private final ProductController controller;
    private List<ProductDto> products = new ArrayList<>();

    public ProductPanel(BackgroundRunner runner, DataChangeNotifier notifier, ProductController controller) {
        super("Товары", runner, notifier, "Категория", "Бренд", "Название", "Цена", "Гарантия");
        this.controller = controller;
        addButton("Добавить", AppTheme.COPPER, () -> openDialog(null));
        addButton("Изменить", AppTheme.GREEN_LIGHT, this::edit);
        addButton("Удалить", AppTheme.BEIGE_DARK, this::delete);
    }

    @Override
    protected void loadData() {
        runner.run(this, () -> {
            List<ProductDto> loaded = controller.getAll();
            SwingUtilities.invokeLater(() -> showProducts(loaded));
        });
    }

    private void showProducts(List<ProductDto> loaded) {
        products = loaded;
        tableModel.setRowCount(0);
        for (ProductDto product : products) {
            tableModel.addRow(new Object[]{product.category(), product.brand(), product.name(),
                    UiFormat.money(product.price()), product.warrantyMonths() + " мес."});
        }
    }

    private void edit() {
        int row = getSelectedRow();
        if (row != -1) {
            openDialog(products.get(row));
        }
    }

    private void delete() {
        int row = getSelectedRow();
        if (row != -1) {
            ProductDto product = products.get(row);
            confirmAndRun("Удалить товар «" + product + "»?", () -> controller.delete(product.id()));
        }
    }

    private void openDialog(ProductDto product) {
        new ProductDialog(this, runner, notifier, controller, product).showDialog();
    }
}
