package com.arduino.telegrambot.feature.physik.filter.spec;

import com.arduino.telegrambot.feature.physik.entity.PhysicsTask;
import com.arduino.telegrambot.feature.physik.entity.Result;
import com.arduino.telegrambot.feature.physik.filter.model.TaskFilter;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public final class TaskSpec {

    private TaskSpec() {}

    public static Specification<PhysicsTask> by(TaskFilter f, Long userId) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();

            if (!f.classNumbers().isEmpty()) {
                p.add(root.get("classNumber").in(f.classNumbers()));
            }
            if (!f.sections().isEmpty()) {
                p.add(root.get("section").in(f.sections()));
            }
            if (!f.taskLevels().isEmpty()) {
                p.add(root.get("taskLevel").in(f.taskLevels()));
            }
            if (!f.titles().isEmpty()) {
                List<Predicate> any = new ArrayList<>();
                for (String t : f.titles()) {
                    any.add(cb.like(
                            cb.lower(root.get("title")),
                            "%" + escapeLike(t.toLowerCase()) + "%",
                            '\\'));
                }
                p.add(cb.or(any.toArray(Predicate[]::new)));
            }
            if (f.excludeCompleted()) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<Result> r = sub.from(Result.class);
                sub.select(r.get("id"))
                        .where(
                                cb.equal(r.get("physicsTask").get("id"), root.get("id")),
                                cb.equal(r.get("user").get("id"), userId));
                p.add(cb.not(cb.exists(sub)));
            }

            return cb.and(p.toArray(Predicate[]::new));
        };
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}