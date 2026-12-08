package com.arduino.telegrambot.handler;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.service.TaskService;
import com.arduino.telegrambot.service.UserDailyTaskService;
import com.arduino.telegrambot.telegram.TelegramService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdditionalTaskMenuHandler implements UpdateHandler{

    @Autowired
    private UserDailyTaskService userDailyTaskService;

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private TaskService taskService;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "additionalTaskMenu".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {

        var byRequiredForStrikeAndActiveNotRequired = taskService.findByRequiredForStrikeAndActiveWithoutExternalTask(true, true);
        var keyboard = keyboardBuilder.buildAdditionalTaskMenuKeyboard(byRequiredForStrikeAndActiveNotRequired);
        telegramService.editRichMessageKeyboard(userRequest.getChatId(), userRequest.getMessageId(), keyboard);
    }
}
