package com.arduino.telegrambot.builder.keyboard;

import com.arduino.telegrambot.builder.button.ButtonBuilder;
import com.arduino.telegrambot.builder.button.procesor.ButtonProcessor;
import com.arduino.telegrambot.entity.Task;
import com.arduino.telegrambot.feature.anki.enummeration.AnkiAnswer;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.enummeration.TaskLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Component
public class KeyboardBuilderImpl implements KeyboardBuilder {

    @Autowired
    private ButtonBuilder buttonBuilder;

    @Autowired
    private ButtonProcessor buttonProcessor;

    @Override
    public InlineKeyboardMarkup buildMainMenu() {

        var physTaskButton = buttonBuilder.buildPhysTaskMenuButton();
        var ankiTaskButton = buttonBuilder.buildAnkiMenuButton();
        var duoCards = buttonBuilder.buildDuoCardsMenuButton();
        var additionalTaskButton = buttonBuilder.buildAdditionalTaskMenuButton();
        var admin = buttonBuilder.buildAdminButton();

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(physTaskButton);

        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(ankiTaskButton);

        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(duoCards);

        var row4 = new ArrayList<InlineKeyboardButton>();
        row4.add(additionalTaskButton);

        var row5 = new ArrayList<InlineKeyboardButton>();
        row5.add(admin);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        rows.add(row4);
        rows.add(row5);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildWaitingForAnswerMenu() {
        var taskMenu = buttonBuilder.buildCancelPhysAnswerButton();

        var cancelAnswer = buttonProcessor.renameButton(taskMenu, "\uD83D\uDEAB Отменить ответ");

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(cancelAnswer);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildBackToPhysTaskMenuFromStatistic() {
        var taskMenu = buttonBuilder.buildPhysTaskMenuButton();

        var cancelAnswer = buttonProcessor.renameButton(taskMenu, "⬅️ Назад");

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(cancelAnswer);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAnkiMenu(List<String> decks) {

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        var row1 = new ArrayList<InlineKeyboardButton>();
        var row2 = new ArrayList<InlineKeyboardButton>();
        for (int i = 0; i < decks.size(); i++) {
            var deckName = decks.get(i);
            var deckNameButton = buttonBuilder.buildDeckNameButton(deckName);
            if (i % 2 == 0) {
                row1.add(deckNameButton);
            } else {
                row2.add(deckNameButton);
            }
        }
        rows.add(row1);
        rows.add(row2);

        var ankiMenu = buttonBuilder.buildMainMenuButton();
        var backToAnkiStartMenu = buttonProcessor.renameButton(ankiMenu, "⬅️ Назад");
        var ankiRow = new ArrayList<InlineKeyboardButton>();
        ankiRow.add(backToAnkiStartMenu);
        rows.add(ankiRow);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAnkiAnswerKeyboard(List<Integer> buttonIndexes) {
        var rows = new ArrayList<List<InlineKeyboardButton>>();

        var row1 = new ArrayList<InlineKeyboardButton>();
        var row2 = new ArrayList<InlineKeyboardButton>();

        var deleteAnkiCardButton = buttonBuilder.buildDeleteAnkiCardButton();
        var markAnkiCardButton = buttonBuilder.buildMarkAnkiCardButton();
        var markAnkiCardButtonProxy = buttonBuilder.buildMarkAnkiCardButton();
        var editProxyButton = buttonProcessor.renameButton(markAnkiCardButtonProxy, "✏️");

        row1.add(editProxyButton);
        row1.add(deleteAnkiCardButton);
        row1.add(markAnkiCardButton);

        for (Integer buttonIndex : buttonIndexes) {
            InlineKeyboardButton answerButton;
            for (AnkiAnswer ankiAnswer : AnkiAnswer.values()) {
                if (ankiAnswer.getIndex() == buttonIndex) {
                    if (buttonIndex % 2 == 1) {
                        answerButton = buttonBuilder.buildAnkiOptionAnswerButton(ankiAnswer);
                        row2.add(answerButton);
                    }
                    break;
                }
            }
        }
        var reversed = row2.reversed();
        rows.add(row1);
        rows.add(reversed);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAnkiAnswerDuoCardsKeyboard(List<Integer> buttonIndexes, String word) {
        var rows = new ArrayList<List<InlineKeyboardButton>>();

        var startWebAppButton = buttonBuilder.buildYouglishStartButton(word);
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(startWebAppButton);
        var row2 = new ArrayList<InlineKeyboardButton>();
        var row3 = new ArrayList<InlineKeyboardButton>();


        for (Integer buttonIndex : buttonIndexes) {
            InlineKeyboardButton answerButton;
            for (AnkiAnswer ankiAnswer : AnkiAnswer.values()) {
                if (ankiAnswer.getIndex() == buttonIndex) {
                    List<InlineKeyboardButton> row;
                    if (buttonIndex <= 2) {
                        row = row2;
                    } else {
                        row = row3;
                    }
                    answerButton = buttonBuilder.buildAnswerOptionDuoCardsButton(ankiAnswer);
                    row.add(answerButton);
                    break;
                }
            }
        }
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAnkiCardKeyboard() {

        var showAnswerButton = buttonBuilder.buildShowAnkiAnswerButton();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(showAnswerButton);

        var deleteAnkiCardButton = buttonBuilder.buildDeleteAnkiCardButton();
        var markAnkiCardButton = buttonBuilder.buildMarkAnkiCardButton();
        var markAnkiCardButtonProxy = buttonBuilder.buildMarkAnkiCardButton();
        var editProxyButton = buttonProcessor.renameButton(markAnkiCardButtonProxy, "✏️");
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(editProxyButton);
        row2.add(deleteAnkiCardButton);
        row2.add(markAnkiCardButton);

        var showDecksButton = buttonBuilder.buildAnkiMenuButton();
        var backToShowDeckNames = buttonProcessor.renameButton(showDecksButton, "⬅️ Назад");
        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(backToShowDeckNames);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAnkiShowAnswerDuoCardsKeyboard(String word) {

        var showAnswerButton = buttonBuilder.buildShowAnswerDuoCardsButton();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(showAnswerButton);

        var startWebAppButton = buttonBuilder.buildYouglishStartButton(word);
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(startWebAppButton);

        var deleteAnkiCardButton = buttonBuilder.buildDeleteAnkiCardButton();
        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(deleteAnkiCardButton);

        var showDecksButton = buttonBuilder.buildDuoCardsMenuButton();
        var backToShowDeckNames = buttonProcessor.renameButton(showDecksButton, "⬅️ Назад");
        var row4 = new ArrayList<InlineKeyboardButton>();
        row4.add(backToShowDeckNames);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        rows.add(row4);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildDuoCardsMenuKeyboard() {
        var startDuoCards = buttonBuilder.buildStartDuoCardsButton();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(startDuoCards);

        var sentenceExampleExercise = buttonBuilder.buildSentenceExampleExercise();
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(sentenceExampleExercise);

        var addNewNote = buttonBuilder.buildAddNewDuoCardButton();
        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(addNewNote);

        var showDecksButton = buttonBuilder.buildMainMenuButton();
        var backToShowDeckNames = buttonProcessor.renameButton(showDecksButton, "⬅️ Назад");
        var row4 = new ArrayList<InlineKeyboardButton>();
        row4.add(backToShowDeckNames);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        rows.add(row4);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildBackToDuoCardsMenuKeyboard() {
        var duoCards = buttonBuilder.buildDuoCardsMenuButton();
        buttonProcessor.renameButton(duoCards, "⬅️ Назад");
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(duoCards);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildBackToAnkiDecksMenu() {
        var ankiMenu = buttonBuilder.buildAnkiMenuButton();
        var renameButton = buttonProcessor.renameButton(ankiMenu, "⬅️ Назад");
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(renameButton);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAppsInfoMenu() {
        var back = buttonBuilder.buildBackToMainMenuButton();

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(back);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildConfirmDeleteCardKeyboard() {
        var confirm = buttonBuilder.buildConfirmDeleteCardButton();
        var cancel = buttonBuilder.buildCancelDeleteCardButton();

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(confirm);
        row1.add(cancel);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildCancelAddNewNoteKeyboard() {
        var cancelAddNewNoteButton = buttonBuilder.buildCancelAddNewNoteButton();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(cancelAddNewNoteButton);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildProcessNewDuoCardKeyboard() {
        var changeExampleButton = buttonBuilder.buildChangeExampleButton();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(changeExampleButton);

        var acceptNewNote = buttonBuilder.buildSaveNewDuoCardButton();
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(acceptNewNote);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildPreviewSaveDuoCardKeyboard() {
        var duoCardsMenuButton = buttonBuilder.buildDuoCardsMenuButton();
        var OkButton = buttonProcessor.renameButton(duoCardsMenuButton, "Ok ✅");
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(OkButton);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildExerciseSentenceKeyboard() {
        var acceptSentenceExercise = buttonBuilder.buildAcceptSentenceExercise();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(acceptSentenceExercise);

        var newSentenceExerciseButton = buttonBuilder.buildSentenceExampleExercise();
        InlineKeyboardButton changeSentenceExerciseButton = buttonProcessor.renameButton(newSentenceExerciseButton, "Сменить задание");
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(changeSentenceExerciseButton);

        var mainMenuButton = buttonBuilder.buildDuoCardsMenuButton();
        var backToMainMenu = buttonProcessor.renameButton(mainMenuButton, "В меню DuoCard");
        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(backToMainMenu);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildCancelSentenceExerciseKeyboard() {
        var cancelExercise = buttonBuilder.buildCancelSentenceExercise();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(cancelExercise);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildResultSentenceExerciseKeyboard() {
        var sentenceExampleExercise = buttonBuilder.buildSentenceExampleExercise();
        var newSentenceExercise = buttonProcessor.renameButton(sentenceExampleExercise, "Новое задание");
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(newSentenceExercise);

        var duoCardsMenuButton = buttonBuilder.buildDuoCardsMenuButton();
        var backToDuoCcardsMenu = buttonProcessor.renameButton(duoCardsMenuButton, "В меню DuoCards.");
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(backToDuoCcardsMenu);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildCancelSaveMediaKeyboard() {
        var cancelSaveMedia = buttonBuilder.buildCancelSaveMedia();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(cancelSaveMedia);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAdminMenuKeyboard() {
        var saveMedia = buttonBuilder.buildSaveMediaButton();
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(saveMedia);

        var mainMenuButton = buttonBuilder.buildMainMenuButton();
        var backToMainMenu = buttonProcessor.renameButton(mainMenuButton, "Назад");
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(backToMainMenu);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildBackToAdminMenu() {
        var mainMenuButton = buttonBuilder.buildAdminButton();
        var backToMainMenu = buttonProcessor.renameButton(mainMenuButton, "Назад");
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(backToMainMenu);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildAdditionalTaskMenuKeyboard(List<Task> additionalTaskList) {
        var rows = new ArrayList<List<InlineKeyboardButton>>();

        additionalTaskList.forEach(task -> {
            var additionalTaskButton = buttonBuilder.buildAdditionalButton(task);
            var row = new ArrayList<InlineKeyboardButton>();
            row.add(additionalTaskButton);
            rows.add(row);
        });

        var mainMenuButton = buttonBuilder.buildMainMenuButton();
        var backToMainMenu = buttonProcessor.renameButton(mainMenuButton, "Назад");

        var row = new ArrayList<InlineKeyboardButton>();
        row.add(backToMainMenu);

        rows.add(row);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildPhysTaskFilterMainMenu(boolean isCompletedExcluded) {
        var isCompletedExcludedButton  = buttonBuilder.buildIsCompletedExcludedButton(isCompletedExcluded);
        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(isCompletedExcludedButton);

        var filterClassButton = buttonBuilder.buildFilterClassButton();
        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(filterClassButton);

        var filterSectionButton = buttonBuilder.buildFilterSectionButton();
        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(filterSectionButton);

        var filterTitleButton = buttonBuilder.buildFilterTitleButton();
        var row4 = new ArrayList<InlineKeyboardButton>();
        row4.add(filterTitleButton);

        var filterTaskLevelButton = buttonBuilder.buildFilterTaskLevelButton();
        var row5 = new ArrayList<InlineKeyboardButton>();
        row5.add(filterTaskLevelButton);

        var resetFilterSettingButton = buttonBuilder.buildResetFilterSettingButton();
        var row6 = new ArrayList<InlineKeyboardButton>();
        row6.add(resetFilterSettingButton);

        var applyFilterSettingButton = buttonBuilder.buildApplyFilterSettingButton();
        var cancelFilterSettingButton = buttonBuilder.buildCancelFilterSettingButton();

        var row7 = new ArrayList<InlineKeyboardButton>();
        row7.add(applyFilterSettingButton);
        row7.add(cancelFilterSettingButton);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        rows.add(row4);
        rows.add(row5);
        rows.add(row6);
        rows.add(row7);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildSectionOptionMenu(Set<Section> activeSectionSet) {
        var rows = new ArrayList<List<InlineKeyboardButton>>();


        Arrays.stream(Section.values()).forEach(section -> {
            var row = new ArrayList<InlineKeyboardButton>();
            boolean isChoiced = activeSectionSet.contains(section);
            var button = buttonBuilder.buildOptionSectionButton(section, isChoiced);
            row.add(button);
            rows.add(row);
        });


        var filterButton = buttonBuilder.buildFilterButton();
        var backButton = buttonProcessor.renameButton(filterButton, "🔙 Назад");
        var row = new ArrayList<InlineKeyboardButton>();
        row.add(backButton);
        rows.add(row);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildClassNumberOptionMenu(Set<Integer> allClassNumberSet, Set<Integer> activeClassNumberSet) {
        var rows = new ArrayList<List<InlineKeyboardButton>>();


        allClassNumberSet.stream().forEach(classNumber -> {
            var row = new ArrayList<InlineKeyboardButton>();
            boolean isChoiced = activeClassNumberSet.contains(classNumber);
            var button = buttonBuilder.buildOptionClassNumberButton(classNumber, isChoiced);
            row.add(button);
            rows.add(row);
        });

        var filterButton = buttonBuilder.buildFilterButton();
        var backButton = buttonProcessor.renameButton(filterButton, "🔙 Назад");
        var row = new ArrayList<InlineKeyboardButton>();
        row.add(backButton);
        rows.add(row);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildTaskLevelOptionMenu(Set<TaskLevel> activeTaskLevels) {
        var rows = new ArrayList<List<InlineKeyboardButton>>();


        Arrays.stream(TaskLevel.values()).forEach(taskLevel -> {
            var row = new ArrayList<InlineKeyboardButton>();
            boolean isChoiced = activeTaskLevels.contains(taskLevel);
            var button = buttonBuilder.buildOptionTaskLevelButton(taskLevel, isChoiced);
            row.add(button);
            rows.add(row);
        });

        var filterButton = buttonBuilder.buildFilterButton();
        var backButton = buttonProcessor.renameButton(filterButton, "🔙 Назад");
        var row = new ArrayList<InlineKeyboardButton>();
        row.add(backButton);
        rows.add(row);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildTitleOptionMenu(Set<String> allTitles, Set<String> activeTitles) {
        var rows = new ArrayList<List<InlineKeyboardButton>>();


        allTitles.stream().forEach(title -> {
            var row = new ArrayList<InlineKeyboardButton>();
            boolean isChoiced = activeTitles.contains(title);
            var button = buttonBuilder.buildOptionTitleButton(title, isChoiced);
            row.add(button);
            rows.add(row);
        });

        var filterButton = buttonBuilder.buildFilterButton();
        var backButton = buttonProcessor.renameButton(filterButton, "🔙 Назад");
        var row = new ArrayList<InlineKeyboardButton>();
        row.add(backButton);
        rows.add(row);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardButton buildSectionStatisticMenu(Section section) {
        return buttonBuilder.buildSectionStatisticButton(section);
    }

    //radTask

    @Override
    public InlineKeyboardMarkup buildRadConverterTaskMenu() {

        var accept = buttonBuilder.buildGiveAnswerButton();
        var cancel = buttonBuilder.buildCancelTaskButton();
        var main = buttonBuilder.buildBackToMainMenuButton();

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(accept);

        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(cancel);

        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(main);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildBackToRadConverterMenu() {
        var radConverterButton = buttonBuilder.buildCancelAnswerButton();
        var cancelAnswer = buttonProcessor.renameButton(radConverterButton, "\uD83D\uDEAB Отменить ответ");

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(cancelAnswer);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildCompletedTaskMenu() {
        var radTaskButton = buttonBuilder.buildRadConverterStartButton();
        var newRadTaskButton = buttonProcessor.renameButton(radTaskButton, "Новое задание");
        var main = buttonBuilder.buildMainMenuButton();

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(newRadTaskButton);

        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(main);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);

        return new InlineKeyboardMarkup(rows);
    }


    //physTask

    @Override
    public InlineKeyboardMarkup buildPhysTaskMainMenu() {
        var newTask = buttonBuilder.buildPhysTaskStartButton();
        var setting = buttonBuilder.buildSettingButton();
        var statistics = buttonBuilder.buildStatisticsButton();
        var showDecksButton = buttonBuilder.buildMainMenuButton();


        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(newTask);

        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(setting);

        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(statistics);

        var backToShowDeckNames = buttonProcessor.renameButton(showDecksButton, "⬅️ Назад");
        var row4 = new ArrayList<InlineKeyboardButton>();
        row4.add(backToShowDeckNames);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);
        rows.add(row4);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildPhysTaskCardMenu(String bookLink) {
        var accept = buttonBuilder.buildGiveAnswerPhysButton();
        var cancel = buttonBuilder.buildCancelPhysTaskButton();
        var openSource = buttonBuilder.buildOpenBookButton(bookLink);
        var back = buttonBuilder.buildPhysTaskMenuButton();

        var renamedBack = buttonProcessor.renameButton(back, "⬅\uFE0F Назад");


        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(accept);

        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(cancel);

        var row4 = new ArrayList<InlineKeyboardButton>();
        row4.add(renamedBack);
        row4.add(openSource);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row3);
        rows.add(row4);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildCompletedPhysTaskWithCorrectMenu() {

        var correctTrue = buttonBuilder.buildCorrectingResultTrueButton();
        var correctFalse = buttonBuilder.buildCorrectingResultFalseButton();
        var askAi = buttonBuilder.buildAskAiButton();

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(correctTrue);
        row1.add(correctFalse);

        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(askAi);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);

        return new InlineKeyboardMarkup(rows);

    }

    @Override
    public InlineKeyboardMarkup buildCompletedPhysTaskWithCorrectMenuWithoutAi() {

        var correctTrue = buttonBuilder.buildCorrectingResultTrueButton();
        var correctFalse = buttonBuilder.buildCorrectingResultFalseButton();
//        var askAi = buttonBuilder.buildAskAiButton();


        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(correctTrue);
        row1.add(correctFalse);

//        var row2 = new ArrayList<InlineKeyboardButton>();
//        row2.add(askAi);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
//        rows.add(row2);

        return new InlineKeyboardMarkup(rows);

    }

    @Override
    public InlineKeyboardMarkup buildSettingMenu(boolean isExclude) {
        var exclude = buttonBuilder.buildExcludeCompletedTaskButton(isExclude);
        var filter = buttonBuilder.buildFilterButton();
        var physMenu = buttonBuilder.buildPhysTaskMenuButton();
        var backToPhysMenu = buttonProcessor.renameButton(physMenu, "⬅️ Назад");

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(exclude);

        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(filter);


        var row3 = new ArrayList<InlineKeyboardButton>();
        row3.add(backToPhysMenu);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildCompletedPhysTaskMenu() {
        var newTask = buttonBuilder.buildPhysTaskStartButton();
        var backToPhysTaskMenu = buttonBuilder.buildPhysTaskMenuButton();
        var renamedBackButton = buttonProcessor.renameButton(backToPhysTaskMenu, "Осн. меню");

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(newTask);

        var row2 = new ArrayList<InlineKeyboardButton>();
        row2.add(renamedBackButton);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);
        rows.add(row2);

        return new InlineKeyboardMarkup(rows);
    }

    @Override
    public InlineKeyboardMarkup buildInfoResultButton(boolean result) {

        var text = result ? "\uD83D\uDFE9 Успешно выполнено \uD83D\uDFE9" : "\uD83D\uDFE5 Провалено \uD83D\uDFE5";
        var infoButton = buttonBuilder.buildInfoButton(text);

        var row1 = new ArrayList<InlineKeyboardButton>();
        row1.add(infoButton);

        var rows = new ArrayList<List<InlineKeyboardButton>>();
        rows.add(row1);

        return new InlineKeyboardMarkup(rows);
    }


}
