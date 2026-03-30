package com.tibette.api.repository;

import com.tibette.api.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByPenNameIgnoreCase(String penName);
    Optional<Author> findByUserId(Long userId);
}
