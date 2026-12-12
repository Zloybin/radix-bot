package com.arduino.telegrambot.feature.physik.filter.handler;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.entity.Task;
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
public class ApplyFilterSetting implements UpdateHandler {

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Autowired
    private TaskSpec taskSpec;

    @Autowired
    private UserFilterService userFilterService;

    @Autowired
    private FilterDraftService filterDraftService;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "applyFilterSetting".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        var userId = userRequest.getChatId();
        var taskFilter = filterDraftService.get(userId);
        userFilterService.save(userId, taskFilter);
        var keyboard = keyboardBuilder.buildSettingMenu(taskFilter.excludeCompleted());
        var text = templateProcessor.processTaskFilterTemplate(taskFilter);
        telegramService.editRichMessage(userId, userRequest.getMessageId(), keyboard, text);
    }
}
