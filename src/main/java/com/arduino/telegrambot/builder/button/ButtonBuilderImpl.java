package com.arduino.telegrambot.builder.button;

import com.arduino.telegrambot.entity.Callback;
import com.arduino.telegrambot.entity.Task;
import com.arduino.telegrambot.enummeration.TaskType;
import com.arduino.telegrambot.feature.anki.enummeration.AnkiAnswer;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.enummeration.TaskLevel;
import com.arduino.telegrambot.service.CallbackService;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.webapp.WebAppInfo;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class ButtonBuilderImpl implements ButtonBuilder {

    @Autowired
    private CallbackService callbackService;

    @Override
    public InlineKeyboardButton buildMainMenuButton() {
        return buildButtonWithoutRequest("start", "Главное меню");

    }

    @Override
    public InlineKeyboardButton buildAppsInfoButton() {
        return buildButtonWithoutRequest("appsInfo", "ℹ Apps Info");
    }

    @Override
    public InlineKeyboardButton buildBackToMainMenuButton() {
        return buildButtonWithoutRequest("backToMainMenu", "\uD83C\uDFE0 Гл. меню");
    }

    //physTask

    @Override
    public InlineKeyboardButton buildPhysTaskMenuButton() {
        return buildButtonWithoutRequest("physTaskMenu", "Задачи по физике");
    }

    @Override
    public InlineKeyboardButton buildAdditionalTaskMenuButton() {
        return buildButtonWithoutRequest("additionalTaskMenu", "Доп. задания");
    }

    @Override
    public InlineKeyboardButton buildStatisticsButton() {
        return buildButtonWithoutRequest("statistics", "\uD83D\uDCCA Статистика");
    }

    @Override
    public InlineKeyboardButton buildSettingButton() {
        return buildButtonWithoutRequest("settingPhys", "🎚️Настройки");
    }

    @Override
    public InlineKeyboardButton buildExcludeCompletedTaskButton(boolean isExclude) {
        String check = isExclude ? "✅" : "☑️";
        return buildButtonWithoutRequest("excludeCompletedTask", String.format("Искл. пройденные %s", check));
    }

    @Override
    public InlineKeyboardButton buildFilterButton() {
        return buildButtonWithoutRequest("filterPhys", "\uD83D\uDD0E Фильтр");
    }

    @Override
    public InlineKeyboardButton buildPhysTaskStartButton() {
        return buildButtonWithoutRequest("physTask", "\uD83D\uDCA1 Решить задачу");
    }




    @Override
    public InlineKeyboardButton buildGiveAnswerPhysButton() {
        return buildButtonWithoutRequest("givePhysAnswer", "\uD83D\uDE4B\uD83C\uDFFB\u200D♂\uFE0F Дать ответ");
    }

    @Override
    public InlineKeyboardButton buildCancelPhysTaskButton() {
        return buildButtonWithoutRequest("cancelPhysTask", "\uD83D\uDD01 Сбросить задачу");
    }

    @Override
    public InlineKeyboardButton buildCancelPhysAnswerButton() {
        return buildButtonWithoutRequest("cancelPhysAnswer", "\uD83D\uDEAB Отменить ответ");
    }

    @Override
    public InlineKeyboardButton buildOpenBookButton(String bookLink) {
        var button = new InlineKeyboardButton();
        button.setText("\uD83D\uDCD6");
        button.setUrl(bookLink);
        return button;
    }


    @Override
    public InlineKeyboardButton buildCorrectingResultTrueButton() {
        return buildButtonWithoutRequest("changeToTrue", "✅");
    }

    @Override
    public InlineKeyboardButton buildCorrectingResultFalseButton() {
        return buildButtonWithoutRequest("changeToFalse", "❌");
    }

    @Override
    public InlineKeyboardButton buildAskAiButton() {
        return buildButtonWithoutRequest("askAi", "\uD83E\uDDE0 Спроси ИИ");
    }

    @Override
    public InlineKeyboardButton buildInfoButton(String text) {
        return buildButtonWithoutRequest("info", text);
    }


    //radConverter

    @Override
    public InlineKeyboardButton buildRadConverterStartButton() {
        return buildButtonWithoutRequest("radConverter", "\uD83D\uDD22 Системы счисления");
    }

    @Override
    public InlineKeyboardButton buildGiveAnswerButton() {
        return buildButtonWithoutRequest("giveAnswer", "Дать ответ");
    }

    @Override
    public InlineKeyboardButton buildCancelTaskButton() {
        return buildButtonWithoutRequest("cancelTask", "Сбросить текущее задание");
    }

    @Override
    public InlineKeyboardButton buildCancelAnswerButton() {
        return buildButtonWithoutRequest("cancelRadAnswer", "🚫 Отменить ответ");
    }


    @Override
    public InlineKeyboardButton buildAnkiMenuButton() {
        return buildButtonWithoutRequest("ankiMenu", "Карточки Anki");
    }

    @Override
    public InlineKeyboardButton buildDeckNameButton(String deckName) {
        return buildButtonWithRequest("showAnkiCard", deckName, deckName);
    }

    @Override
    public InlineKeyboardButton buildShowAnkiAnswerButton() {
        return buildButtonWithoutRequest("showAnkiAnswer", "Показать ответ");
    }

    @Override
    public InlineKeyboardButton buildDeleteAnkiCardButton() {
        return buildButtonWithoutRequest("confirmDeleteAnkiCard", "⛔️");
    }

    @Override
    public InlineKeyboardButton buildAnkiOptionAnswerButton(AnkiAnswer ankiAnswer) {
        return buildButtonWithRequest("processAnkiAnswer", ankiAnswer.getButtonText(), String.valueOf(ankiAnswer.getIndex()));
    }


    @Override
    public InlineKeyboardButton buildDuoCardsMenuButton() {
        return buildButtonWithoutRequest("duoCardsMenu", "DuoCards");
    }

    @Override
    public InlineKeyboardButton buildStartDuoCardsButton() {
        return buildButtonWithoutRequest("startDuoCards", "Начать занятие");
    }

    @Override
    public InlineKeyboardButton buildYouglishStartButton(String word) {

        WebAppInfo webAppInfo = new WebAppInfo();

        String url = /*"https://app.radixbot.eu.org/?word="*/"https://lafayette-vampire-cancel-huntington.trycloudflare.com/?word=" +
                URLEncoder.encode(word, StandardCharsets.UTF_8);
        webAppInfo.setUrl(url);

        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText("Открыть в Youglish");
        button.setWebApp(webAppInfo);
        return button;
    }

    @Override
    public InlineKeyboardButton buildShowAnswerDuoCardsButton() {
        return buildButtonWithoutRequest("showAnswerDuocards", "Показать ответ");
    }

    @Override
    public InlineKeyboardButton buildAnswerOptionDuoCardsButton(AnkiAnswer ankiAnswer) {
        var hash = getHashWithRequest("duoCardsAnswer", String.valueOf(ankiAnswer.getIndex()));
        var button = new InlineKeyboardButton();
        button.setText(ankiAnswer.getButtonText());
        button.setCallbackData(String.valueOf(hash));
        return button;
    }

    @Override
    public InlineKeyboardButton buildAddNewDuoCardButton() {
        return buildButtonWithoutRequest("addNewNote", "Добавить новую карточку");
    }

    @Override
    public InlineKeyboardButton buildCancelAddNewNoteButton() {
        return buildButtonWithoutRequest("cancelAddNewNote", "Отменить добавление новой карточки");
    }

    @Override
    public InlineKeyboardButton buildChangeExampleButton() {
        return buildButtonWithoutRequest("changeExample", "Сменить пример");
    }

    @Override
    public InlineKeyboardButton buildSaveNewDuoCardButton() {
        return buildButtonWithoutRequest("saveDuoCard", "Сохранить новую карточку");
    }

    @Override
    public InlineKeyboardButton buildSentenceExampleExercise() {
        return buildButtonWithoutRequest("sentenceExercise", "Упражнение с предложениями");
    }

    @Override
    public InlineKeyboardButton buildChangeSentenceExercise() {
        return buildButtonWithoutRequest("changeSentenceExercise", "Сменить задание");
    }

    @Override
    public InlineKeyboardButton buildCancelSentenceExercise() {
        return buildButtonWithoutRequest("cancelSentenceExercise", "Отменить ответ");
    }

    @Override
    public InlineKeyboardButton buildAcceptSentenceExercise() {
        return buildButtonWithoutRequest("acceptSentenceExercise", "Дать ответ");
    }

    @Override
    public InlineKeyboardButton buildCancelSaveMedia() {
        return buildButtonWithoutRequest("cancelSaveMedia", "Отменить сохранение файла");
    }

    @Override
    public InlineKeyboardButton buildAdminButton() {
        return buildButtonWithoutRequest("adminMenu", "Админка");
    }

    @Override
    public InlineKeyboardButton buildSaveMediaButton() {
        return buildButtonWithoutRequest("saveMedia", "Сохранить медиа");
    }

    @Override
    public InlineKeyboardButton buildCancelDeleteCardButton() {
        return buildButtonWithoutRequest("cancelDeleteCard", "🚫 Отменить");
    }

    @Override
    public InlineKeyboardButton buildConfirmDeleteCardButton() {
        return buildButtonWithoutRequest("deleteAnkiCard", "✅ Подтвердить");
    }

    @Override
    public InlineKeyboardButton buildMarkAnkiCardButton() {
        return buildButtonWithoutRequest("markAnkiCard", "🚩");
    }


    private @NonNull Long getHashWithoutRequest(String handler) {
        var callback = Callback.builder()
                .handler(handler)
                .build();
        var hash = Long.valueOf(callback.hashCode());
        callback.setId(hash);
        if (!callbackService.existBy(hash)) {
            callbackService.save(callback);
        }
        return hash;
    }

    private @NonNull Long getHashWithRequest(String handler, String request) {
        var callback = Callback.builder()
                .handler(handler)
                .request(request)
                .build();
        var hash = Long.valueOf(callback.hashCode());
        callback.setId(hash);
        if (!callbackService.existBy(hash)) {
            callbackService.save(callback);
        }
        return hash;
    }

    @Override
    public InlineKeyboardButton buildButtonWithoutRequest(String handler, String buttonText) {
        var hash = getHashWithoutRequest(handler);
        var button = new InlineKeyboardButton();
        button.setText(buttonText);
        button.setCallbackData(String.valueOf(hash));
        return button;
    }

    @Override
    public InlineKeyboardButton buildButtonWithRequest(String handler, String buttonText, String request) {
        var hash = getHashWithRequest(handler, request);
        var button = new InlineKeyboardButton();
        button.setText(buttonText);
        button.setCallbackData(String.valueOf(hash));
        return button;
    }

    @Override
    public InlineKeyboardButton buildFilterSectionButton() {
        var hash = getHashWithoutRequest("filterSectionOptions");
        var button = new InlineKeyboardButton();
        button.setText("Раздел");
        button.setCallbackData(String.valueOf(hash));
        return button;
    }

    @Override
    public InlineKeyboardButton buildFilterTitleButton() {
        var hash = getHashWithoutRequest("filterTitleOptions");
        var button = new InlineKeyboardButton();
        button.setText("Тема");
        button.setCallbackData(String.valueOf(hash));
        return button;
    }

    @Override
    public InlineKeyboardButton buildOptionSectionButton(Section section, boolean isChoiced) {
        var buttonText = isChoiced ? section.getRussianName() + "✅" : section.getRussianName();
        return buildButtonWithRequest("filterSectionChoice", buttonText, section.name());
    }

    @Override
    public InlineKeyboardButton buildOptionClassNumberButton(int classNumber, boolean isChoiced) {
        var buttonText = classNumber + " класс";

        if(isChoiced){
            buttonText = buttonText + " ✅";
        }

        return buildButtonWithRequest("filterClassNumberChoice", buttonText, String.valueOf(classNumber));
    }

    @Override
    public InlineKeyboardButton buildOptionTaskLevelButton(TaskLevel taskLevel, boolean isChoiced) {
        var  buttonText = taskLevel.getTitle();
        if(isChoiced){
            buttonText = buttonText + " ✅";
        }

        return buildButtonWithRequest("filterTaskLevelChoice", buttonText, taskLevel.name());
    }

    @Override
    public InlineKeyboardButton buildOptionTitleButton(String title, boolean isChoiced) {
        var  buttonText = title;
        if(isChoiced){
            buttonText = buttonText + " ✅";
        }

        return buildButtonWithRequest("filterTitleChoice", buttonText, title);
    }

    @Override
    public InlineKeyboardButton buildIsCompletedExcludedButton(boolean isCompletedExcluded) {
        var  buttonText = "Искл. пройденные";
        if(isCompletedExcluded){
            buttonText = buttonText + " ✅";
        }else{
            buttonText = buttonText + " ☑️";
        }

        return buildButtonWithoutRequest("filterExcludeCompleted", buttonText);
    }

    @Override
    public InlineKeyboardButton buildApplyFilterSettingButton() {
        return buildButtonWithoutRequest("applyFilterSetting", "Применить");
    }

    @Override
    public InlineKeyboardButton buildCancelFilterSettingButton() {
        return buildButtonWithoutRequest("cancelFilterSetting", "Не применять");
    }

    @Override
    public InlineKeyboardButton buildResetFilterSettingButton() {
        return buildButtonWithoutRequest("resetFilterSetting", "Сбросить");
    }

    @Override
    public InlineKeyboardButton buildSectionStatisticButton(Section section) {
        return buildButtonWithRequest("sectionStatistic", section.getRussianName(), section.name());
    }


    @Override
    public InlineKeyboardButton buildFilterTaskLevelButton() {
        var hash = getHashWithoutRequest("filterTaskLevelOptions");
        var button = new InlineKeyboardButton();
        button.setText("Уровень сложности");
        button.setCallbackData(String.valueOf(hash));
        return button;
    }

    @Override
    public InlineKeyboardButton buildFilterClassButton() {
        var hash = getHashWithoutRequest("filterClassNumberOptions");
        var button = new InlineKeyboardButton();
        button.setText("Класс");
        button.setCallbackData(String.valueOf(hash));
        return button;
    }

    @Override
    public InlineKeyboardButton buildAdditionalButton(Task task) {
        return buildButtonWithRequest("additionalTask", task.getTaskType().getDescription(), task.getCode());
    }
}
