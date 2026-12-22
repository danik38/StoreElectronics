package com.electronics.app.presentation.ui;

import com.electronics.app.application.dto.EmployeeDto;
import com.electronics.app.application.dto.StockDto;
import com.electronics.app.application.dto.StoreDto;
import com.electronics.app.domain.exception.AppException;
import com.electronics.app.domain.exception.ValidationException;
import com.electronics.app.presentation.controller.SaleController;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Окно новой продажи. Списки продавцов и товаров зависят от выбранного магазина. */
public class SaleDialog extends FormDialog {

    private final SaleController controller;
    private final List<EmployeeDto> employees;
    private final List<StockDto> stocks;

    // Выбранные товары: id товара -> количество
    private final Map<Integer, Integer> quantities = new HashMap<>();
    // Какой товар стоит в какой строке таблицы
    private final List<Integer> cartProductIds = new ArrayList<>();

    private final JComboBox<StoreDto> storeBox = new JComboBox<>();
    private final JComboBox<EmployeeDto> employeeBox = new JComboBox<>();
    private final JComboBox<StockDto> productBox = new JComboBox<>();
    private final JTextField quantityField = new JTextField("1", 5);
    private final ReadOnlyTableModel cartModel = new ReadOnlyTableModel("Товар", "Цена", "Кол-во", "Сумма");
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel totalLabel = new JLabel();

    public SaleDialog(Component parent, BackgroundRunner runner, DataChangeNotifier notifier,
                      SaleController controller, List<StoreDto> stores,
                      List<EmployeeDto> employees, List<StockDto> stocks) {
        super(parent, "Новая продажа", runner, notifier);
        this.controller = controller;
        this.employees = employees;
        this.stocks = stocks;

        for (StoreDto store : stores) {
            storeBox.addItem(store);
        }
        storeBox.addActionListener(event -> storeChanged());

        addField("Магазин", storeBox);
        addField("Продавец", employeeBox);
        addField("Товар", productBox);
        addField("Количество", createQuantityPanel());
        addWide(createCartTable());
        totalLabel.setFont(AppTheme.font(Font.BOLD, 16));
        addWide(createTotalPanel());
        storeChanged();
    }

    // Другой магазин - другие продавцы и товары, поэтому выбранное очищаем
    private void storeChanged() {
        StoreDto store = (StoreDto) storeBox.getSelectedItem();
        quantities.clear();
        employeeBox.removeAllItems();
        productBox.removeAllItems();
        for (EmployeeDto employee : employees) {
            if (employee.storeId() == store.id()) {
                employeeBox.addItem(employee);
            }
        }
        for (StockDto stock : stocks) {
            if (stock.storeId() == store.id() && stock.quantity() > 0) {
                productBox.addItem(stock);
            }
        }
        showCart();
    }

    private void addToCart() {
        StockDto stock = (StockDto) productBox.getSelectedItem();
        if (stock == null) {
            showWarning("В этом магазине нет товаров в наличии");
            return;
        }
        try {
            // Повторное добавление того же товара заменяет количество
            quantities.put(stock.productId(), controller.parseQuantity(quantityField.getText()));
            showCart();
        } catch (AppException e) {
            showWarning(e.getMessage());
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            showWarning("Сначала выберите товар в таблице");
            return;
        }
        quantities.remove(cartProductIds.get(row));
        showCart();
    }

    private void showCart() {
        cartModel.setRowCount(0);
        cartProductIds.clear();
        StoreDto store = (StoreDto) storeBox.getSelectedItem();
        long total = 0;
        for (StockDto stock : stocks) {
            Integer quantity = quantities.get(stock.productId());
            if (stock.storeId() == store.id() && quantity != null) {
                long sum = stock.price() * quantity;
                total += sum;
                cartProductIds.add(stock.productId());
                cartModel.addRow(new Object[]{stock.productName(), UiFormat.money(stock.price()),
                        quantity, UiFormat.money(sum)});
            }
        }
        totalLabel.setText("Итого: " + UiFormat.money(total));
    }

    @Override
    protected UiTask createSaveTask() {
        StoreDto store = (StoreDto) storeBox.getSelectedItem();
        EmployeeDto employee = (EmployeeDto) employeeBox.getSelectedItem();
        // Копия, чтобы фоновый поток не зависел от того, что происходит в окне
        Map<Integer, Integer> selected = new HashMap<>(quantities);
        return () -> {
            if (employee == null) {
                throw new ValidationException("В этом магазине нет сотрудников");
            }
            controller.create(store.id(), employee.id(), selected);
        };
    }

    private JPanel createQuantityPanel() {
        JButton addButton = AppTheme.createButton("Добавить в продажу", AppTheme.GREEN_LIGHT);
        addButton.addActionListener(event -> addToCart());
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.add(quantityField, BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel createTotalPanel() {
        JButton removeButton = AppTheme.createButton("Убрать товар", AppTheme.BEIGE_DARK);
        removeButton.addActionListener(event -> removeFromCart());
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(totalLabel, BorderLayout.WEST);
        panel.add(removeButton, BorderLayout.EAST);
        return panel;
    }

    private JScrollPane createCartTable() {
        AppTheme.styleTable(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(230);
        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setPreferredSize(new Dimension(560, 170));
        return scroll;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Новая продажа", JOptionPane.WARNING_MESSAGE);
    }
}
