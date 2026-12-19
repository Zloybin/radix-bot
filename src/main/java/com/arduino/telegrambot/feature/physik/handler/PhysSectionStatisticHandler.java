package com.arduino.telegrambot.feature.physik.handler;

import com.arduino.telegrambot.feature.physik.service.PhysicsTaskService;
import com.arduino.telegrambot.ui.ProgressBarProcessor;
import com.arduino.telegrambot.builder.keyboard.KeyboardBuilder;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.handler.UpdateHandler;
import com.arduino.telegrambot.feature.physik.model.SectionProgress;
import com.arduino.telegrambot.model.UserRequest;
import com.arduino.telegrambot.feature.physik.service.ResultService;
import com.arduino.telegrambot.telegram.TelegramService;
import com.arduino.telegrambot.ui.template.TemplateProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

@Component
public class PhysSectionStatisticHandler implements UpdateHandler {

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private PhysicsTaskService physicsTaskService;

    @Autowired
    private KeyboardBuilder keyboardBuilder;

    @Autowired
    private ProgressBarProcessor progressBarProcessor;

    @Autowired
    private TemplateProcessor templateProcessor;

    @Override
    public boolean isApplicable(UserRequest userRequest) {
        return "sectionStatistic".equals(userRequest.getHandler());
    }

    @Override
    public void handle(UserRequest userRequest) {
        String sectionValue = userRequest.getRequest();
        Section selectedSection = Section.valueOf(sectionValue);
        SectionProgress selectedSectionProgress = SectionProgress.builder().build();

        List<SectionProgress> sectionProgresses = new ArrayList<>();
        for (Section section : Section.values()) {
            var sectionTaskCount = physicsTaskService.getSectionTaskCount(section);
            var completedTaskCount = resultService.getCompletedTaskInSectionFromUserCount(userRequest.getChatId(), section.name());
            var failedTaskCount = resultService.getFailedTaskInSectionFromUserCount(userRequest.getChatId(), section.name());
            var progressBar = progressBarProcessor.createProgressBar(sectionTaskCount, completedTaskCount, failedTaskCount);
            var percentage = progressBarProcessor.calculateCompletionPercentage(sectionTaskCount, completedTaskCount, failedTaskCount);
            String[] split = section.getRussianName().split(" ");

            InlineKeyboardButton inlineKeyboardButton = keyboardBuilder.buildSectionStatisticMenu(section);

            var sectionProgress = SectionProgress.builder()
                    .section("(" + split[0] + ")")
                    .totalTasks(sectionTaskCount)
                    .completedTasks(completedTaskCount)
                    .failedTasks(failedTaskCount)
                    .fullName(section.getRussianName())
                    .progressBar(progressBar)
                    .hash(inlineKeyboardButton.getCallbackData())
                    .completionPercentage(percentage)
                    .build();
            sectionProgresses.add(sectionProgress);

            if(section.equals(selectedSection)){
                selectedSectionProgress = sectionProgress;
            }
        }



        var text = templateProcessor.processStatisticTemplate(sectionProgresses, selectedSectionProgress);
        var keyboard = keyboardBuilder.buildBackToPhysTaskMenuFromStatistic();

        telegramService.editRichMessage(userRequest.getChatId(), userRequest.getMessageId(), keyboard, text);
    }

}
