package com.arduino.telegrambot.service;

import com.arduino.telegrambot.entity.User;
import com.arduino.telegrambot.entity.UserDailyTask;
import com.arduino.telegrambot.enummeration.TaskStatus;
import com.arduino.telegrambot.repository.UserDailyTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDailyTaskServiceImpl implements UserDailyTaskService {

    @Autowired
    private UserDailyTaskRepository userDailyTaskRepository;

    @Override
    public void save(UserDailyTask userDailyTask) {
        userDailyTaskRepository.save(userDailyTask);
    }

    @Override
    public UserDailyTask findByUserDailyTaskId_UserIdAndUserDailyTaskId_DateAndUserDailyTaskId_TaskId(Long userId, Long taskId, LocalDate date) {
        return userDailyTaskRepository.findByUserDailyTaskId_UserIdAndUserDailyTaskId_DateAndUserDailyTaskId_TaskId(userId, date, taskId);
    }
}
