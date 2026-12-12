package com.arduino.telegrambot.feature.physik.filter.service;

import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.UnaryOperator;

@Service
public class FilterDraftService {
    private final Cache<Long, TaskFilter> drafts = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(15))
            .maximumSize(10_000)
            .build();

    public TaskFilter get(long chatId) {
        return drafts.get(chatId, id -> TaskFilter.empty());
    }

    public TaskFilter update(long chatId, UnaryOperator<TaskFilter> change) {
        return drafts.asMap().compute(chatId,
                (id, f) -> change.apply(f == null ? TaskFilter.empty() : f));
    }

    public void discard(long chatId) { drafts.invalidate(chatId); }
}