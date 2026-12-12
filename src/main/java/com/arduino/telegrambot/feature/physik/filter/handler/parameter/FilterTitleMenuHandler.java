package com.arduino.telegrambot.feature.physik.filter.handler.parameter;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.feature.physik.filter.service.FilterDraftService;
import com.arduino.telegrambot.feature.physik.service.PhysicsTaskService;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.telegram.TelegramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class FilterTitleMenuHandler implements UpdateHandler {

        @Autowired
        private KeyboardBuilder keyboardBuilder;

        @Autowired
        private PhysicsTaskService physicsTaskService;

        @Autowired
        private FilterDraftService filterDraftService;

        @Autowired
        private TelegramService telegramService;

        @Override
        public boolean isApplicable(UserRequest userRequest) {
            return "filterTitleOptions".equals(userRequest.getHandler());
        }

        @Override
        public void handle(UserRequest userRequest) {
            var taskFilter = filterDraftService.get(userRequest.getChatId());
            Set<String> activeTaskLevels = taskFilter.titles();
            Set<String> distinctTitles = physicsTaskService.findDistinctTitles();
            var keyboard = keyboardBuilder.buildTitleOptionMenu(distinctTitles, activeTaskLevels);
            telegramService.editRichMessageKeyboard(userRequest.getChatId(), userRequest.getMessageId(), keyboard);
        }
    }
