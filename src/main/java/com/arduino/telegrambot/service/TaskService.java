package com.arduino.telegrambot.service;

import com.arduino.telegrambot.entity.Task;

import java.util.List;

public interface TaskService {
    Task findByCode(String code);
    List<Task> findByActive( boolean isActive);
    List<Task> findByRequiredForStrikeAndActiveWithoutExternalTask(boolean isRequiredForStrike, boolean isActive);

}
