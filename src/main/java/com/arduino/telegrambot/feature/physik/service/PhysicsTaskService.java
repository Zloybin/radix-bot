package com.arduino.telegrambot.feature.physik.service;

import com.arduino.telegrambot.feature.physik.entity.PhysicsTask;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public interface PhysicsTaskService {

    PhysicsTask findRandomFilteredById(Long id, TaskFilter taskFilter);
    int getRandomPhysTaskId();
    Long getRandomPhysTaskId(List<Long> completedTaskIds);

    Set<Integer> findDistinctClassNumbers();
    Set<String> findDistinctTitles();

    int getSectionTaskCount(Section section);
    long count();

    PhysicsTask findById(Long id);
}
