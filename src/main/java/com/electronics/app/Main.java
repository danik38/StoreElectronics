package com.electronics.app;

import com.electronics.app.application.usecase.EmployeeService;
import com.electronics.app.application.usecase.ProductService;
import com.electronics.app.application.usecase.SaleService;
import com.electronics.app.application.usecase.StockService;
import com.electronics.app.application.usecase.StoreService;
import com.electronics.app.domain.exception.RepositoryException;
import com.electronics.app.domain.factory.ProductFactory;
import com.electronics.app.domain.repository.EmployeeRepository;
import com.electronics.app.domain.repository.ProductRepository;
import com.electronics.app.domain.repository.SaleRepository;
import com.electronics.app.domain.repository.StockRepository;
import com.electronics.app.domain.repository.StoreRepository;
import com.electronics.app.infrastructure.datasource.DatabaseConfig;
import com.electronics.app.infrastructure.repository.EmployeeRepositoryImpl;
import com.electronics.app.infrastructure.repository.ProductRepositoryImpl;
import com.electronics.app.infrastructure.repository.SaleRepositoryImpl;
import com.electronics.app.infrastructure.repository.StockRepositoryImpl;
import com.electronics.app.infrastructure.repository.StoreRepositoryImpl;
import com.electronics.app.presentation.controller.EmployeeController;
import com.electronics.app.presentation.controller.ProductController;
import com.electronics.app.presentation.controller.SaleController;
import com.electronics.app.presentation.controller.StockController;
import com.electronics.app.presentation.controller.StoreController;
import com.electronics.app.presentation.ui.AppTheme;
import com.electronics.app.presentation.ui.BackgroundRunner;
import com.electronics.app.presentation.ui.BasePanel;
import com.electronics.app.presentation.ui.DataChangeNotifier;
import com.electronics.app.presentation.ui.EmployeePanel;
import com.electronics.app.presentation.ui.MainFrame;
import com.electronics.app.presentation.ui.ProductPanel;
import com.electronics.app.presentation.ui.SalePanel;
import com.electronics.app.presentation.ui.StockPanel;
import com.electronics.app.presentation.ui.StorePanel;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.List;

/**
 * Запуск программы. Только здесь создаются все объекты и связываются слои:
 * репозитории -> сервисы -> контроллеры -> окно.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                AppTheme.apply();
                DatabaseConfig databaseConfig = new DatabaseConfig();
                databaseConfig.checkConnection();
                startApplication(databaseConfig);
            } catch (RepositoryException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "База данных", JOptionPane.ERROR_MESSAGE);
            } catch (UnsupportedLookAndFeelException e) {
                e.printStackTrace();
            }
        });
    }

    private static void startApplication(DatabaseConfig databaseConfig) {
        // Слева интерфейс из domain, справа реализация для MySQL (инверсия зависимостей)
        StoreRepository storeRepository = new StoreRepositoryImpl(databaseConfig);
        ProductRepository productRepository = new ProductRepositoryImpl(databaseConfig);
        EmployeeRepository employeeRepository = new EmployeeRepositoryImpl(databaseConfig);
        StockRepository stockRepository = new StockRepositoryImpl(databaseConfig);
        SaleRepository saleRepository = new SaleRepositoryImpl(databaseConfig);

        StoreController stores = new StoreController(
                new StoreService(storeRepository, employeeRepository));
        ProductController products = new ProductController(
                new ProductService(productRepository, new ProductFactory()));
        EmployeeController employees = new EmployeeController(
                new EmployeeService(employeeRepository, storeRepository));
        StockController stocks = new StockController(
                new StockService(stockRepository, storeRepository, productRepository));
        SaleController sales = new SaleController(
                new SaleService(saleRepository, storeRepository, employeeRepository, stockRepository));

        BackgroundRunner runner = new BackgroundRunner();
        DataChangeNotifier notifier = new DataChangeNotifier();
        List<BasePanel> panels = List.of(
                new StorePanel(runner, notifier, stores),
                new ProductPanel(runner, notifier, products),
                new EmployeePanel(runner, notifier, employees, stores),
                new StockPanel(runner, notifier, stocks, stores, products),
                new SalePanel(runner, notifier, sales, stores, employees, stocks));
        for (BasePanel panel : panels) {
            notifier.addListener(panel);
        }

        new MainFrame(panels, runner).setVisible(true);
        notifier.notifyListeners(); // первая загрузка: все разделы читают базу параллельно
    }
}
