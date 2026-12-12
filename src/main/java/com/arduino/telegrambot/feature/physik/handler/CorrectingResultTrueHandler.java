package com.arduino.telegrambot.feature.physik.handler;

import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.enummeration.UserState;
import com.arduino.telegrambot.feature.physik.service.PhysicsTaskService;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.feature.physik.service.ResultService;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.service.UserService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CorrectingResultTrueHandler implements UpdateHandler {

    @Autowired
    private UserService userService;

    @Autowired
    private PhysicsTaskService physicsTaskService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "changeToTrue".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        var user = userService.findById(userRequest.getChatId());
        var physTaskId = user.getPhysTaskId();

        var task = physicsTaskService.findById(physTaskId);

        var actualResult = user.getResults().stream()
                .filter(result -> result.getPhysicsTask().getId().equals(task.getId()))
                .findFirst();

        boolean updatedResultValue = true;
        var infoButton = keyboardBuilder.buildInfoResultButton(updatedResultValue);
        actualResult.ifPresent(result -> {
            result.setResult(updatedResultValue);
            resultService.save(result);
            System.out.println(String.format("Результат с id: %s был изменен на значение: true", result.getId()));
        });

        user.setState(UserState.FREE);
        user.setPhysTaskId(0);
        user.setMessageId(0);
        userService.save(user);


        var keyboard = keyboardBuilder.buildCompletedPhysTaskMenu();
        var text = templateProcessor.processSuccessCorrectTemplate(task.getId(), updatedResultValue);

        telegramService.editRichMessageKeyboard(userRequest.getChatId(), userRequest.getMessageId(), infoButton);
        telegramService.sendRichMessage(userRequest.getChatId(), keyboard, text);
    }
}
