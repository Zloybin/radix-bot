package com.arduino.telegrambot.feature.physik.validator;

import com.arduino.telegrambot.entity.User;
import com.arduino.telegrambot.feature.physik.repository.PhysicsTaskRepository;
import com.arduino.telegrambot.feature.physik.entity.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Component
@RequiredArgsConstructor
public class PhysAnswerValidator {

    @Autowired
    private final PhysicsTaskRepository physTaskRepository;

    public Result validatePhysAnswer(User user, String answer) {
        System.out.println(user.getPhysTaskId());
        var task = physTaskRepository.findById(user.getPhysTaskId()).get();
        System.out.println(task);
        var rightAnswer = task.getAnswer();

        return Result.builder()
                .result(answer.equals(rightAnswer))
                .userAnswer(answer)
                .dueDate(LocalDate.now(ZoneId.systemDefault()))
                .physicsTask(task)
                .user(user)
                .build();
    }
}
