package com.arduino.telegrambot.feature.additional.handler;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.entity.Task;
import com.arduino.telegrambot.entity.User;
import com.arduino.telegrambot.entity.UserDailyTask;
import com.arduino.telegrambot.entity.UserDailyTaskId;
import com.arduino.telegrambot.enummeration.TaskStatus;
import com.arduino.telegrambot.feature.duocards.DuoCardsSentenceUtil;
import com.arduino.telegrambot.feature.duocards.sentence.entity.DuoCardsSentenceDailyInfo;
import com.arduino.telegrambot.feature.duocards.sentence.entity.DuoCardsSentenceDailyInfoId;
import com.arduino.telegrambot.feature.duocards.sentence.service.DuoCardsSentenceDailyInfoService;
import com.arduino.telegrambot.feature.physik.service.ResultService;
import com.arduino.telegrambot.feature.physik.util.PhysicsTaskSettingValueUtil;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.service.TaskService;
import com.arduino.telegrambot.service.UserDailyTaskService;
import com.arduino.telegrambot.service.UserService;
import com.arduino.telegrambot.statistick.service.StatisticsCalculationService;
import com.arduino.telegrambot.statistick.service.StrikeCalculationService;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
public class AdditionalTaskHandler implements UpdateHandler {

    @Autowired
    private UserDailyTaskService userDailyTaskService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private StatisticsCalculationService statisticsCalculationService;

    @Autowired
    private StrikeCalculationService strikeCalculationService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private DuoCardsSentenceDailyInfoService duoCardsSentenceDailyInfoService;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "additionalTask".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {

        var task = taskService.findByCode(userRequest.getRequest());
        var userDailyTask = userDailyTaskService.findByUserDailyTaskId_UserIdAndUserDailyTaskId_DateAndUserDailyTaskId_TaskId(userRequest.getChatId(), task.getId(), LocalDate.now(ZoneId.systemDefault()));

        if (userDailyTask == null) {
            User user = userService.findById(userRequest.getChatId());

            UserDailyTaskId userDailyTaskId = new UserDailyTaskId();
            userDailyTaskId.setUserId(user.getId());
            userDailyTaskId.setTaskId(task.getId());
            userDailyTaskId.setDate(LocalDate.now(ZoneId.systemDefault()));
            userDailyTask = new UserDailyTask();
            userDailyTask.setUserDailyTaskId(userDailyTaskId);
            userDailyTask.setUser(user);
            userDailyTask.setTask(task);
            userDailyTask.setStatus(TaskStatus.NOT_COMPLETED);
            userDailyTask.setRequiredForStrikeSnapshot(task.isRequiredForStrike());

            userDailyTaskService.save(userDailyTask);
        }
        var updatedTaskStatus = TaskStatus.COMPLETED.equals(userDailyTask.getStatus()) ? TaskStatus.NOT_COMPLETED : TaskStatus.COMPLETED;
        userDailyTask.setStatus(updatedTaskStatus);
        userDailyTaskService.save(userDailyTask);

        var user = userService.findById(userRequest.getChatId());

        String firstname = user.getFirstname();
        String lastname = user.getLastname();
        var dailyTaskInfoList = statisticsCalculationService.getTodayDailyTaskInfoList(user);
        var strikeInfoList = strikeCalculationService.getStrikeActualWeek(user);
        var completedPhysicsTaskCount = resultService.countCompletedPhysTaskToday(user);
        int physicsTaskGoalValue = PhysicsTaskSettingValueUtil.PHYSICS_TASK_GOAL_VALUE;
        var duoCardsSentenceDailyInfo = duoCardsSentenceDailyInfoService.getCompletedDuoCardsSentenceToday(user);

        if(duoCardsSentenceDailyInfo == null){
            var duoCardsSentenceDailyInfoId = DuoCardsSentenceDailyInfoId.builder()
                    .date(LocalDate.now(ZoneId.systemDefault()))
                    .userId(user.getId())
                    .build();

            duoCardsSentenceDailyInfo = DuoCardsSentenceDailyInfo.builder()
                    .duoCardsSentenceDailyInfoId(duoCardsSentenceDailyInfoId)
                    .completedDuoCardsSentenceTaskCount(0)
                    .user(user)
                    .duoCardsSentenceGoal(DuoCardsSentenceUtil.PHYSICS_TASK_COUNT)
                    .build();
            duoCardsSentenceDailyInfoService.save(duoCardsSentenceDailyInfo);
        }
        int actualStrikeValue = strikeCalculationService.getActualStrikeValue(user.getId());
        int updatedBestStrikeValue = getUpdatedBestStrikeValue(user, actualStrikeValue);

        var text = templateProcessor.processGreetingsTemplate(firstname, lastname, dailyTaskInfoList, strikeInfoList, completedPhysicsTaskCount, physicsTaskGoalValue, duoCardsSentenceDailyInfo.getCompletedDuoCardsSentenceTaskCount(), duoCardsSentenceDailyInfo.getDuoCardsSentenceGoal(), actualStrikeValue, updatedBestStrikeValue);
        List<Task> tasks = taskService.findByRequiredForStrikeAndActiveWithoutExternalTask(true, true);
        var keyboard = keyboardBuilder.buildAdditionalTaskMenuKeyboard(tasks);

        User savedUser = userService.save(user);
        telegramService.editRichMessage(user.getId(), userRequest.getMessageId(), keyboard, text);
    }

    private int getUpdatedBestStrikeValue(User user, int actualStrikeValue) {
        int bestStrikeValue = user.getBestStrikesCount();
        int updatedBestStrikeValue = actualStrikeValue > bestStrikeValue
                ? actualStrikeValue
                : bestStrikeValue;

        if (bestStrikeValue != updatedBestStrikeValue) {
            user.setBestStrikesCount(actualStrikeValue);
        }

        return updatedBestStrikeValue;
    }
}
