package com.arduino.telegrambot.builder.keyboard;

import com.arduino.telegrambot.entity.Task;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.enummeration.TaskLevel;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;
import java.util.Set;


public interface KeyboardBuilder {
    InlineKeyboardMarkup buildMainMenu();

    //radTask
    InlineKeyboardMarkup buildRadConverterTaskMenu();
    InlineKeyboardMarkup buildBackToRadConverterMenu();
    InlineKeyboardMarkup buildCompletedTaskMenu();

    //physTask
    InlineKeyboardMarkup buildPhysTaskMainMenu();
    InlineKeyboardMarkup buildSettingMenu(boolean isExclude);
    InlineKeyboardMarkup buildWaitingForAnswerMenu();
    InlineKeyboardMarkup buildBackToPhysTaskMenuFromStatistic();

    InlineKeyboardMarkup buildPhysTaskCardMenu(String bookLink);
    InlineKeyboardMarkup buildCompletedPhysTaskWithCorrectMenu();
    InlineKeyboardMarkup buildCompletedPhysTaskWithCorrectMenuWithoutAi();
    InlineKeyboardMarkup buildCompletedPhysTaskMenu();
    InlineKeyboardMarkup buildInfoResultButton(boolean result);

    //anki
    InlineKeyboardMarkup buildAnkiMenu(List<String> decks);
    InlineKeyboardMarkup buildAnkiCardKeyboard();
    InlineKeyboardMarkup buildAnkiAnswerKeyboard(List<Integer> buttons);
    InlineKeyboardMarkup buildBackToAnkiDecksMenu();


    InlineKeyboardMarkup buildDuoCardsMenuKeyboard();
    InlineKeyboardMarkup buildAnkiShowAnswerDuoCardsKeyboard(String word);
    InlineKeyboardMarkup buildAnkiAnswerDuoCardsKeyboard(List<Integer> buttons, String word);
    InlineKeyboardMarkup buildBackToDuoCardsMenuKeyboard();

    InlineKeyboardMarkup buildAppsInfoMenu();

    InlineKeyboardMarkup buildConfirmDeleteCardKeyboard();

    InlineKeyboardMarkup buildCancelAddNewNoteKeyboard();

    InlineKeyboardMarkup buildProcessNewDuoCardKeyboard();

    InlineKeyboardMarkup buildPreviewSaveDuoCardKeyboard();

    InlineKeyboardMarkup buildExerciseSentenceKeyboard();

    InlineKeyboardMarkup buildCancelSentenceExerciseKeyboard();

    InlineKeyboardMarkup buildResultSentenceExerciseKeyboard();

    InlineKeyboardMarkup buildCancelSaveMediaKeyboard();

    InlineKeyboardMarkup buildAdminMenuKeyboard();

    InlineKeyboardMarkup buildBackToAdminMenu();

    InlineKeyboardMarkup buildAdditionalTaskMenuKeyboard(List<Task> additionalTaskList);

    InlineKeyboardMarkup buildPhysTaskFilterMainMenu(boolean isCompletedExcluded);

    InlineKeyboardMarkup buildSectionOptionMenu(Set<Section> activeSectionSet);
    InlineKeyboardMarkup buildClassNumberOptionMenu(Set<Integer> allClassNumberSet, Set<Integer> activeClassNumberSet);

    InlineKeyboardMarkup buildTaskLevelOptionMenu(Set<TaskLevel> taskLevels);

    InlineKeyboardMarkup buildTitleOptionMenu(Set<String> allTitles, Set<String> activeTitles);

    InlineKeyboardButton buildSectionStatisticMenu(Section section);


}
