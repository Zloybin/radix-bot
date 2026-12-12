package com.arduino.telegrambot.feature.physik.filter.handler.parameter;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.arduino.telegrambot.feature.physik.filter.service.FilterDraftService;
import com.arduino.telegrambot.feature.physik.filter.service.UserFilterService;
import com.arduino.telegrambot.feature.physik.filter.spec.TaskSpec;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

@Component
public class CancelFilterSettingHandler implements UpdateHandler {

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private UserFilterService userFilterService;

    @Autowired
    private FilterDraftService filterDraftService;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "cancelFilterSetting".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        Long userId = userRequest.getChatId();
        var taskFilter = userFilterService.load(userId);
        var keyboard = keyboardBuilder.buildSettingMenu(taskFilter.excludeCompleted());
        filterDraftService.update(userId, f -> taskFilter);
        var text = templateProcessor.processTaskFilterTemplate(taskFilter);
        telegramService.editRichMessage(userId, userRequest.getMessageId(), keyboard, text);

    }
}
