package com.arduino.telegrambot.feature.physik.filter.entity;

import com.arduino.telegrambot.entity.User;
import com.arduino.telegrambot.feature.physik.enummeration.Section;
import com.arduino.telegrambot.feature.physik.enummeration.TaskLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "user_filter")
@Getter @Setter
public class UserFilterEntity {

    @Id
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @ElementCollection
    @CollectionTable(name = "user_filter_class_numbers",
            joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "class_number", nullable = false)
    private Set<Integer> classNumbers = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "user_filter_sections",
            joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "section", nullable = false)
    private Set<Section> sections = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "user_filter_task_levels",
            joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "task_level", nullable = false)
    private Set<TaskLevel> taskLevels = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "user_filter_titles",
            joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "title", nullable = false)
    private Set<String> titles = new HashSet<>();

    @Column(name = "exclude_completed", nullable = false)
    private boolean excludeCompleted;

    // геттеры/сеттеры, конструктор по умолчанию
}