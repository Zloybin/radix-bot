package com.arduino.telegrambot.util;

import com.arduino.telegrambot.entity.Task;
import com.arduino.telegrambot.enummeration.TaskType;

import java.util.List;

public class TaskUtil {
    public final static List<TaskType> EXTERNAL_TASKS = List.of(
            TaskType.ANKI,
            TaskType.DUO_CARDS_SENTENCE,
            TaskType.DUO_CARDS_WEB,
            TaskType.PHYSICS);
}
