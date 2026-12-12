package com.arduino.telegrambot.feature.physik.filter.repository;

import com.arduino.telegrambot.feature.physik.filter.entity.UserFilterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserFilterRepository extends JpaRepository<UserFilterEntity, Long> { }