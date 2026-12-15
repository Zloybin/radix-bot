package com.arduino.telegrambot.feature.physik.handler;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.enummeration.UserState;
import com.arduino.telegrambot.feature.physik.entity.PhysicsTask;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.arduino.telegrambot.feature.physik.filter.service.FilterDraftService;
import com.arduino.telegrambot.feature.physik.filter.service.UserFilterService;
import com.arduino.telegrambot.feature.physik.filter.spec.TaskSpec;
import com.arduino.telegrambot.feature.physik.service.PhysicsTaskService;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.service.UserService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PhysTaskHandler implements UpdateHandler {

    private final String handlerCallback = "physTask";

    @Autowired
    private PhysicsTaskService physicsTaskService;

    @Autowired
    private UserService userService;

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
        return handlerCallback.equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {

        Long userId = userRequest.getChatId();
        var user = userService.findById(userId);

        long randomTaskId;

        if (user.getPhysTaskId() == 0) {

            var taskFilter = userFilterService.load(userId);
            randomTaskId = physicsTaskService.findRandomFilteredById(userId, taskFilter).getId();
            user.setPhysTaskId(randomTaskId);

        } else {
            randomTaskId = user.getPhysTaskId();
        }

        user.setState(UserState.FREE);

        userService.save(user);

        var physTask = physicsTaskService.findById(randomTaskId);

        var section = physTask.getSection().getRussianName();
        var title = physTask.getTitle();
        var taskNumber = physTask.getTaskNumber();
        var selfTaskNumber = physTask.getSelfTaskNumber();
        var taskLevel = physTask.getTaskLevel().getTitle();
        var taskText = physTask.getTaskText();
        var pageNumber = physTask.getPageNumber();
        var bookLink = physTask.getPageLink();

        var text = templateProcessor.processPhysTaskTemplate(section, title, taskNumber, selfTaskNumber, taskLevel, taskText, pageNumber);

        var keyboard = keyboardBuilder.buildPhysTaskCardMenu(bookLink);

        telegramService.editRichMessage(userId, userRequest.getMessageId(), keyboard, text);

    }
}
