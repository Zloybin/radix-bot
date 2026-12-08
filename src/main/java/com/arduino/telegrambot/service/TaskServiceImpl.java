package com.arduino.telegrambot.service;

import com.arduino.telegrambot.entity.Task;
import com.arduino.telegrambot.repository.TaskRepository;
import com.arduino.telegrambot.repository.UserDailyTaskRepository;
import com.arduino.telegrambot.util.TaskUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Override
    public Task findByCode(String code) {
        return taskRepository.findByCode(code);
    }

    @Override
    public List<Task> findByRequiredForStrikeAndActive(boolean isRequiredForStrike, boolean isActive) {
        return taskRepository.findByRequiredForStrikeAndActive(isRequiredForStrike, isActive);
    }

    @Override
    public List<Task> findByRequiredForStrikeAndActiveWithoutExternalTask(boolean isRequiredForStrike, boolean isActive) {
        return findByRequiredForStrikeAndActive(isRequiredForStrike, isActive)
                .stream().filter(task -> !TaskUtil.EXTERNAL_TASKS.contains(task.getTaskType())).toList();
    }
}
