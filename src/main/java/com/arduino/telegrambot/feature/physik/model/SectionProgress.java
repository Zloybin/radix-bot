package com.arduino.telegrambot.feature.physik.model;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

@Builder
@Setter
@Getter
public class SectionProgress {

    private final String section;
    private final String progressBar;
    private final long totalTasks;
    private final long completedTasks;
    private final long failedTasks;
    private final int completionPercentage;
    private final String hash;
    private final String fullName;

    public SectionProgress(
            String section,
            String progressBar,
            long totalTasks,
            long completedTasks,
            long failedTasks,
            int completionPercentage,
            String hash,
            String fullName
    ) {
        this.section = section;
        this.progressBar = progressBar;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.failedTasks = failedTasks;
        this.completionPercentage = completionPercentage;
        this.hash = hash;
        this.fullName = fullName;

    }
}
