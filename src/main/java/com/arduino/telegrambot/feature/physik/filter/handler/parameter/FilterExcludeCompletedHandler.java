package com.arduino.telegrambot.feature.physik.filter.handler.parameter;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.arduino.telegrambot.feature.physik.filter.service.FilterDraftService;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FilterExcludeCompletedHandler implements UpdateHandler {

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Autowired
    private FilterDraftService filterDraftService;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "filterExcludeCompleted".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        TaskFilter update = filterDraftService.update(
                userRequest.getChatId(),
                f -> f.withExcludeCompleted(!f.excludeCompleted()));

        var keyboard = keyboardBuilder.buildPhysTaskFilterMainMenu(update.excludeCompleted());
        String text = templateProcessor.processTaskFilterTemplate(update);

        telegramService.editRichMessage(
                userRequest.getChatId(), userRequest.getMessageId(), keyboard, text);
    }
}