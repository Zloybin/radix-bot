package com.arduino.telegrambot.feature.physik.filter.service;

import com.arduino.telegrambot.feature.physik.filter.entity.UserFilterEntity;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.arduino.telegrambot.feature.physik.filter.repository.UserFilterRepository;
import com.arduino.telegrambot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class UserFilterServiceImpl implements UserFilterService{

    @Autowired
    private UserFilterRepository userFilterRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public TaskFilter load(long userId) {
        return userFilterRepository.findById(userId)
                .map(e -> new TaskFilter(
                        Set.copyOf(e.getClassNumbers()),
                        Set.copyOf(e.getSections()),
                        Set.copyOf(e.getTaskLevels()),
                        Set.copyOf(e.getTitles()),
                        e.isExcludeCompleted()))
                .orElseGet(TaskFilter::empty);
    }

    @Transactional
    public void save(long userId, TaskFilter f) {
        var e = userFilterRepository.findById(userId).orElseGet(() -> {
            var n = new UserFilterEntity();
            n.setUser(userRepository.getReferenceById(userId));
            return n;
        });
        replace(e.getClassNumbers(), f.classNumbers());
        replace(e.getSections(), f.sections());
        replace(e.getTaskLevels(), f.taskLevels());
        replace(e.getTitles(), f.titles());
        e.setExcludeCompleted(f.excludeCompleted());
        userFilterRepository.save(e);
    }

    private static <T> void replace(Set<T> target, Set<T> source) {
        target.clear();
        target.addAll(source);
    }
}
