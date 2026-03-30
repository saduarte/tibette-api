package com.tibette.api.repository;

import com.tibette.api.entity.Prompt;
import com.tibette.api.entity.Prompt.PromptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromptRepository extends JpaRepository<Prompt, Long> {
    Page<Prompt> findByStatus(PromptStatus status, Pageable pageable);
    Page<Prompt> findAllByOrderByPostedAtDesc(Pageable pageable);
}
