package com.arduino.telegrambot.feature.physik.filter.model;

import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.enummeration.TaskLevel;

import java.util.HashSet;
import java.util.Set;

public record TaskFilter(
        Set<Integer> classNumbers,
        Set<Section> sections,
        Set<TaskLevel> taskLevels,
        Set<String> titles,
        boolean excludeCompleted) {

    public static TaskFilter empty() {
        return new TaskFilter(Set.of(), Set.of(), Set.of(), Set.of(), false);
    }

    public TaskFilter toggleClassNumbers(Integer cn) {
        Set<Integer> updatedClassNumbers = toggled(classNumbers, cn);
        return new TaskFilter(updatedClassNumbers, sections, taskLevels, titles, excludeCompleted);
    }

    public TaskFilter toggleSection(Section s) {
        Set<Section> updatedSections = toggled(sections, s);
        return new TaskFilter(classNumbers, updatedSections, taskLevels, titles, excludeCompleted);
    }

    public TaskFilter toggleTaskLevels(TaskLevel tl) {
        Set<TaskLevel> updatedTaskLevel = toggled(taskLevels, tl);
        return new TaskFilter(classNumbers, sections, updatedTaskLevel, titles, excludeCompleted);
    }

    public TaskFilter toggleTitles(String t) {
        Set<String> updatedTitles = toggled(titles, t);
        return new TaskFilter(classNumbers, sections, taskLevels, updatedTitles, excludeCompleted);
    }

    public TaskFilter withExcludeCompleted(boolean ec) {
        return new TaskFilter(classNumbers, sections, taskLevels, titles, ec);
    }

    private static <T> Set<T> toggled(Set<T> set, T value) {
        var copy = new HashSet<>(set);
        if (!copy.remove(value)) copy.add(value);
        return Set.copyOf(copy);
    }

}