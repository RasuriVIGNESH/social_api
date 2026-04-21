package com.vignesh.social_api.repository;

import com.vignesh.social_api.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BotRepository extends JpaRepository<Bot, Long> {
}
