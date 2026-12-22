package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.ProductDto;
import com.electronics.app.application.dto.StockDto;
import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.presentation.controller.ProductController;
import com.electronics.app.presentation.controller.StockController;
import com.electronics.app.presentation.controller.StoreController;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/** Раздел «Остатки». */
public class StockPanel extends BasePanel {

    private final StockController controller;
    private final StoreController storeController;
    private final ProductController productController;
    private List<StockDto> stocks = new ArrayList<>();

    public StockPanel(BackgroundRunner runner, DataChangeNotifier notifier, StockController controller,
                      StoreController storeController, ProductController productController) {
        super("Остатки", runner, notifier, "Магазин", "Товар", "Цена", "Количество");
        this.controller = controller;
        this.storeController = storeController;
        this.productController = productController;
        addButton("Добавить", AppTheme.COPPER, this::openAddDialog);
        addButton("Изменить", AppTheme.GREEN_LIGHT, this::edit);
        addButton("Удалить", AppTheme.BEIGE_DARK, this::delete);
    }

    @Override
    protected void loadData() {
        runner.run(this, () -> {
            List<StockDto> loaded = controller.getAll();
            SwingUtilities.invokeLater(() -> showStocks(loaded));
        });
    }

    private void showStocks(List<StockDto> loaded) {
        stocks = loaded;
        tableModel.setRowCount(0);
        for (StockDto stock : stocks) {
            tableModel.addRow(new Object[]{stock.storeName(), stock.productName(),
                    UiFormat.money(stock.price()), stock.quantity() + " шт."});
        }
    }

    private void openAddDialog() {
        runner.run(this, () -> {
            List<StoreDto> stores = storeController.getAll();
            List<ProductDto> products = productController.getAll();
            SwingUtilities.invokeLater(() -> {
                if (stores.isEmpty() || products.isEmpty()) {
                    showMessage("Сначала добавьте магазин и товар");
                } else {
                    new StockDialog(this, runner, notifier, controller, stores, products).showDialog();
                }
            });
        });
    }

    private void edit() {
        int row = getSelectedRow();
        if (row != -1) {
            new QuantityDialog(this, runner, notifier, controller, stocks.get(row)).showDialog();
        }
    }

    private void delete() {
        int row = getSelectedRow();
        if (row != -1) {
            StockDto stock = stocks.get(row);
            confirmAndRun("Убрать «" + stock.productName() + "» из магазина «" + stock.storeName() + "»?",
                    () -> controller.delete(stock.id()));
        }
    }
}
