package com.arduino.telegrambot.feature.physik.filter.service;

import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;

public interface UserFilterService {
    TaskFilter load(long userId);
    void save(long userId, TaskFilter f);
}
