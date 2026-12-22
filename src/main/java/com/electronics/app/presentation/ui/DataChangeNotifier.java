package com.electronics.app.presentation.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * ПАТТЕРН «Наблюдатель» (Observer). Экраны подписываются здесь на изменения.
 * Например, после продажи сами обновятся и продажи, и остатки.
 */
public class DataChangeNotifier {

    private final List<DataChangeListener> listeners = new ArrayList<>();

    public void addListener(DataChangeListener listener) {
        listeners.add(listener);
    }

    public void notifyListeners() {
        for (DataChangeListener listener : listeners) {
            listener.dataChanged();
        }
    }
}
