package com.electronics.app.presentation.ui;

import com.electronics.app.domain.exception.AppException;

/** Работа для фонового потока. Обычный Runnable не подошёл: он не умеет бросать checked-исключения. */
public interface UiTask {

    void execute() throws AppException;
}
