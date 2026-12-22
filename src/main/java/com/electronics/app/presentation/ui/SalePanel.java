package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.EmployeeDto;
import com.electronics.app.application.dto.SaleDto;
import com.electronics.app.application.dto.StockDto;
import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.presentation.controller.EmployeeController;
import com.electronics.app.presentation.controller.SaleController;
import com.electronics.app.presentation.controller.StockController;
import com.electronics.app.presentation.controller.StoreController;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/** Раздел «Продажи». Продажу нельзя изменить, только отменить: тогда товар вернётся на остаток. */
public class SalePanel extends BasePanel {

    private final SaleController controller;
    private final StoreController storeController;
    private final EmployeeController employeeController;
    private final StockController stockController;
    private List<SaleDto> sales = new ArrayList<>();

    public SalePanel(BackgroundRunner runner, DataChangeNotifier notifier, SaleController controller,
                     StoreController storeController, EmployeeController employeeController,
                     StockController stockController) {
        super("Продажи", runner, notifier, "№", "Дата", "Магазин", "Продавец", "Товары", "Сумма");
        this.controller = controller;
        this.storeController = storeController;
        this.employeeController = employeeController;
        this.stockController = stockController;
        setColumnWidths(40, 100, 180, 130, 300, 110);
        addButton("Новая продажа", AppTheme.COPPER, this::openDialog);
        addButton("Отменить продажу", AppTheme.BEIGE_DARK, this::cancel);
    }

    @Override
    protected void loadData() {
        runner.run(this, () -> {
            List<SaleDto> loaded = controller.getAll();
            SwingUtilities.invokeLater(() -> showSales(loaded));
        });
    }

    private void showSales(List<SaleDto> loaded) {
        sales = loaded;
        tableModel.setRowCount(0);
        for (SaleDto sale : sales) {
            tableModel.addRow(new Object[]{sale.id(), UiFormat.date(sale.date()), sale.storeName(),
                    sale.sellerName(), sale.products(), UiFormat.money(sale.total())});
        }
    }

    private void openDialog() {
        runner.run(this, () -> {
            List<StoreDto> stores = storeController.getAll();
            List<EmployeeDto> employees = employeeController.getAll();
            List<StockDto> stocks = stockController.getAll();
            SwingUtilities.invokeLater(() -> {
                if (stores.isEmpty()) {
                    showMessage("Сначала добавьте магазин");
                } else {
                    new SaleDialog(this, runner, notifier, controller, stores, employees, stocks).showDialog();
                }
            });
        });
    }

    private void cancel() {
        int row = getSelectedRow();
        if (row != -1) {
            SaleDto sale = sales.get(row);
            confirmAndRun("Отменить продажу №" + sale.id() + "? Товар вернётся на остаток.",
                    () -> controller.cancel(sale.id()));
        }
    }

    private void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}
