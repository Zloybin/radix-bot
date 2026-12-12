package com.arduino.telegrambot.feature.physik.service;

import com.arduino.telegrambot.feature.physik.entity.PhysicsTask;
import com.arduino.telegrambot.entity.User;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import com.arduino.telegrambot.feature.physik.filter.spec.TaskSpec;
import com.arduino.telegrambot.feature.physik.repository.PhysicsTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

@Service
public class PhysicsTaskServiceImpl implements PhysicsTaskService{

    private Random random = new Random();

    @Autowired
    private PhysicsTaskRepository physicsTaskRepository;

    @Override
    public PhysicsTask findRandomFilteredById(Long userId, TaskFilter taskFilter) {
        var specification = TaskSpec.by(taskFilter, userId);
        List<PhysicsTask> all = physicsTaskRepository.findAll(specification);

        var ids = all
                .stream()
                .map(PhysicsTask::getId)
                .toList();
        int randomIndex = random.nextInt(ids.size() - 1);
        return all.get(randomIndex);
    }

    public Long getRandomPhysTaskId(List<Long> completedTaskIds){
        List<Long> uncompletedTask = physicsTaskRepository.findIdsByIdIn(completedTaskIds);
        int randomId = random.nextInt(uncompletedTask.size() - 1);
        return uncompletedTask.get(randomId);
    }

    public int getRandomPhysTaskId(){
        return new Random().nextInt((int) count());
    }

    public PhysicsTask findById(Long id){
        Optional<PhysicsTask> optionalUsTask = physicsTaskRepository.findById(id);
        if(optionalUsTask.isPresent()){
            return optionalUsTask.get();
        }else {
            throw new IllegalArgumentException(String.format("Задания с id: %d не существует.", id));
        }
    }

    public long count() {
        return physicsTaskRepository.count();
    }


    public int getSectionTaskCount(Section section) {
        return physicsTaskRepository.countBySection(section);
    }

    @Override
    public Set<Integer> findDistinctClassNumbers() {
        return physicsTaskRepository.findDistinctClassNumbers();
    }

    @Override
    public Set<String> findDistinctTitles() {
        return physicsTaskRepository.findDistinctTitles();
    }

}
