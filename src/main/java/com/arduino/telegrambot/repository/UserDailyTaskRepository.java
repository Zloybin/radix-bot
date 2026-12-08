package com.arduino.telegrambot.repository;

import com.arduino.telegrambot.entity.User;
import com.arduino.telegrambot.entity.UserDailyTask;
import com.arduino.telegrambot.entity.UserDailyTaskId;
import com.arduino.telegrambot.enummeration.TaskStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface UserDailyTaskRepository extends CrudRepository<UserDailyTask, UserDailyTaskId> {
    List<UserDailyTask> findAllByUserAndUserDailyTaskId_Date(User user, LocalDate date);
    UserDailyTask findByUserDailyTaskId_UserIdAndUserDailyTaskId_DateAndUserDailyTaskId_TaskId(Long userId, LocalDate date, Long taskId);

    @Query("""
        SELECT t.userDailyTaskId.date
        FROM UserDailyTask t
        WHERE t.user.id = :userId
          AND t.status = 'NOT_COMPLETED'
          AND t.requiredForStrikeSnapshot = true
        ORDER BY t.userDailyTaskId.date DESC
        """)
    List<LocalDate> findFailedDateList(@Param("userId") Long userId);
}
