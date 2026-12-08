package com.arduino.telegrambot.service;

import com.arduino.telegrambot.entity.UserDailyTask;
import com.arduino.telegrambot.enummeration.TaskStatus;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface UserDailyTaskService {
    void save(UserDailyTask userDailyTask);
    UserDailyTask findByUserDailyTaskId_UserIdAndUserDailyTaskId_DateAndUserDailyTaskId_TaskId(Long userId, Long taskId, LocalDate date);
}
