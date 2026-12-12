package com.arduino.telegrambot.feature.physik.filter.handler.parameter;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.arduino.telegrambot.feature.physik.filter.service.FilterDraftService;
import com.arduino.telegrambot.feature.physik.service.PhysicsTaskService;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class FilterClassNumberChoiceHandler implements UpdateHandler {

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Autowired
    private PhysicsTaskService physicsTaskService;

    @Autowired
    private FilterDraftService filterDraftService;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "filterClassNumberChoice".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        int classNumber = Integer.parseInt(userRequest.getRequest());

        TaskFilter update = filterDraftService.update(
                userRequest.getChatId(), f -> f.toggleClassNumbers(classNumber));


        Set<Integer> distinctClassNumbers = physicsTaskService.findDistinctClassNumbers();
        var keyboard = keyboardBuilder.buildClassNumberOptionMenu(distinctClassNumbers, update.classNumbers());
        String text = templateProcessor.processTaskFilterTemplate(update);

        telegramService.editRichMessage(
                userRequest.getChatId(), userRequest.getMessageId(), keyboard, text);
    }
}