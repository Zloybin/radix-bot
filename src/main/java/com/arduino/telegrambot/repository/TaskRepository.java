package com.arduino.telegrambot.repository;

import com.arduino.telegrambot.entity.Task;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends CrudRepository<Task, Long> {
    Task findByCode(String code);
    List<Task> findByActive( boolean isActive);
    List<Task> findByRequiredForStrikeAndActive(boolean isRequiredForStrike, boolean isActive);
}
