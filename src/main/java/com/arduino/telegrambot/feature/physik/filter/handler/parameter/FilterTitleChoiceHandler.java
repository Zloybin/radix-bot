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

/**
 * Нажатие на кнопку с названием, уже добавленным в фильтр, убирает его.
 * В callback_data передаётся не сам текст (лимит 64 байта), а его hashCode.
 * Добавление новых названий идёт отдельным обработчиком текстовых сообщений.
 */
@Component
public class FilterTitleChoiceHandler implements UpdateHandler {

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
        return "filterTitleChoice".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        String title = userRequest.getRequest();

        TaskFilter update = filterDraftService.update(
                userRequest.getChatId(),
                f -> f.toggleTitles(title));

        Set<String> distinctTitles = physicsTaskService.findDistinctTitles();

        var keyboard = keyboardBuilder.buildTitleOptionMenu(distinctTitles, update.titles());
        String text = templateProcessor.processTaskFilterTemplate(update);

        telegramService.editRichMessage(
                userRequest.getChatId(), userRequest.getMessageId(), keyboard, text);
    }
}