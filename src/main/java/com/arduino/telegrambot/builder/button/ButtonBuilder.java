package com.arduino.telegrambot.builder.button;

import com.arduino.telegrambot.entity.Task;
import com.arduino.telegrambot.feature.anki.enummeration.AnkiAnswer;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.enummeration.TaskLevel;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

public interface ButtonBuilder {

    InlineKeyboardButton buildMainMenuButton();

    InlineKeyboardButton buildAppsInfoButton();

    InlineKeyboardButton buildBackToMainMenuButton();

    //physTask
    InlineKeyboardButton buildPhysTaskMenuButton();

    InlineKeyboardButton buildAdditionalTaskMenuButton();

    InlineKeyboardButton buildStatisticsButton();

    InlineKeyboardButton buildSettingButton();

    InlineKeyboardButton buildExcludeCompletedTaskButton(boolean isExclude);

    InlineKeyboardButton buildFilterButton();

    InlineKeyboardButton buildPhysTaskStartButton();

    InlineKeyboardButton buildGiveAnswerPhysButton();

    InlineKeyboardButton buildCancelPhysTaskButton();

    InlineKeyboardButton buildCancelPhysAnswerButton();

    InlineKeyboardButton buildOpenBookButton(String bookLink);

    InlineKeyboardButton buildCorrectingResultTrueButton();

    InlineKeyboardButton buildCorrectingResultFalseButton();

    InlineKeyboardButton buildAskAiButton();

    InlineKeyboardButton buildInfoButton(String text);

    //radConverter
    InlineKeyboardButton buildRadConverterStartButton();

    InlineKeyboardButton buildGiveAnswerButton();

    InlineKeyboardButton buildCancelTaskButton();

    InlineKeyboardButton buildCancelAnswerButton();

    //Anki
    InlineKeyboardButton buildAnkiMenuButton();

    InlineKeyboardButton buildDeckNameButton(String deckName);

    InlineKeyboardButton buildShowAnkiAnswerButton();

    InlineKeyboardButton buildDeleteAnkiCardButton();

    InlineKeyboardButton buildAnkiOptionAnswerButton(AnkiAnswer ankiAnswer);

    InlineKeyboardButton buildCancelDeleteCardButton();

    InlineKeyboardButton buildConfirmDeleteCardButton();

    InlineKeyboardButton buildMarkAnkiCardButton();

    //DuoCard
    InlineKeyboardButton buildDuoCardsMenuButton();

    InlineKeyboardButton buildStartDuoCardsButton();

    InlineKeyboardButton buildYouglishStartButton(String word);

    InlineKeyboardButton buildShowAnswerDuoCardsButton();

    InlineKeyboardButton buildAnswerOptionDuoCardsButton(AnkiAnswer ankiAnswer);

    InlineKeyboardButton buildAddNewDuoCardButton();

    InlineKeyboardButton buildCancelAddNewNoteButton();

    InlineKeyboardButton buildChangeExampleButton();

    InlineKeyboardButton buildSaveNewDuoCardButton();

    InlineKeyboardButton buildSentenceExampleExercise();

    InlineKeyboardButton buildChangeSentenceExercise();

    InlineKeyboardButton buildCancelSentenceExercise();

    InlineKeyboardButton buildAcceptSentenceExercise();

    InlineKeyboardButton buildCancelSaveMedia();

    InlineKeyboardButton buildAdminButton();

    InlineKeyboardButton buildSaveMediaButton();

    InlineKeyboardButton buildAdditionalButton(Task task);

    InlineKeyboardButton buildButtonWithoutRequest(String handler, String buttonText);

    InlineKeyboardButton buildButtonWithRequest(String handler, String buttonText, String request);

    InlineKeyboardButton buildFilterSectionButton();

    InlineKeyboardButton buildFilterClassButton();

    InlineKeyboardButton buildFilterTaskLevelButton();

    InlineKeyboardButton buildFilterTitleButton();

    InlineKeyboardButton buildOptionSectionButton(Section section, boolean isChoiced);

    InlineKeyboardButton buildOptionClassNumberButton(int classNumber, boolean isChoiced);

    InlineKeyboardButton buildOptionTaskLevelButton(TaskLevel taskLevel, boolean isChoiced);

    InlineKeyboardButton buildOptionTitleButton(String title, boolean isChoiced);

    InlineKeyboardButton buildIsCompletedExcludedButton(boolean isCompletedExcluded);

    InlineKeyboardButton buildApplyFilterSettingButton();

    InlineKeyboardButton buildCancelFilterSettingButton();
    InlineKeyboardButton buildResetFilterSettingButton();

    InlineKeyboardButton buildSectionStatisticButton(Section section);
}
