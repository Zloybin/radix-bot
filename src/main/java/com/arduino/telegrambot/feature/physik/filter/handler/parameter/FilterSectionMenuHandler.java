package com.arduino.telegrambot.feature.physik.filter.handler.parameter;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.filter.service.FilterDraftService;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.telegram.TelegramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class FilterSectionMenuHandler implements UpdateHandler {

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private FilterDraftService filterDraftService;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "filterSectionOptions".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        var taskFilter = filterDraftService.get(userRequest.getChatId());
        Set<Section> activeSectionsSet = taskFilter.sections();
        var keyboard = keyboardBuilder.buildSectionOptionMenu(activeSectionsSet);
        telegramService.editRichMessageKeyboard(userRequest.getChatId(), userRequest.getMessageId(), keyboard);
    }
}
