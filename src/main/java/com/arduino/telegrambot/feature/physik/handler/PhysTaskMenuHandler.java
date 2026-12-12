package com.arduino.telegrambot.feature.physik.handler;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.arduino.telegrambot.feature.physik.filter.service.UserFilterService;
import com.arduino.telegrambot.feature.physik.service.PhysicsTaskService;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.service.UserService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class PhysTaskMenuHandler implements UpdateHandler {

    @Autowired
    private UserService userService;

    @Autowired
    private PhysicsTaskService physicsTaskService;

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private UserFilterService userFilterService;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "physTaskMenu".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        var user = userService.findById(userRequest.getChatId());
        var userName = user.getFirstname() + " " + user.getLastname();
        var tasksCount = physicsTaskService.count();
        var completedTaskCount = user.getResults().size();
        var taskFilter = userFilterService.load(user.getId());

        String text = templateProcessor.processUserProfileTemplate(userName, tasksCount, completedTaskCount, taskFilter);

        var keyboard = keyboardBuilder.buildPhysTaskMainMenu();

        telegramService.editRichMessage(userRequest.getChatId(), userRequest.getMessageId(), keyboard, text);
    }
}
