package com.arduino.telegrambot.feature.physik.repository;

import com.arduino.telegrambot.feature.physik.entity.PhysicsTask;
import com.arduino.telegrambot.entity.User;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.filter.spec.TaskSpec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Repository
public interface PhysicsTaskRepository extends JpaRepository<PhysicsTask, Long>, JpaSpecificationExecutor<PhysicsTask> {
    @Query("SELECT pt.id FROM PhysicsTask pt WHERE pt.id NOT IN :ids")
    List<Long> findIdsByIdIn(@Param("ids") List<Long> ids);

    int countBySection(Section section);

    @Query("select distinct t.title from PhysicsTask t order by t.title")
    Set<String> findDistinctTitles();

    @Query("select distinct t.classNumber from PhysicsTask t order by t.classNumber")
    Set<Integer> findDistinctClassNumbers();
}
