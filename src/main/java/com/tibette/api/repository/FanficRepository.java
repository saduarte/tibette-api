package com.tibette.api.repository;

import com.tibette.api.entity.Fanfic;
import com.tibette.api.enums.FicStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FanficRepository extends JpaRepository<Fanfic, Long> {

    // Busca fanfics aprovadas (grade pública)
    Page<Fanfic> findByStatus(FicStatus status, Pageable pageable);

    // Busca pendentes para fila de moderação
    List<Fanfic> findByStatusOrderBySubmittedAtAsc(FicStatus status);

    // Busca por título ou autora (busca pública)
    @Query("""
        SELECT f FROM Fanfic f
        WHERE f.status = 'APPROVED'
        AND (LOWER(f.title) LIKE LOWER(CONCAT('%', :query, '%'))
        OR LOWER(f.author.penName) LIKE LOWER(CONCAT('%', :query, '%')))
        """)
    Page<Fanfic> searchApproved(@Param("query") String query, Pageable pageable);

    // Busca por tag
    @Query("""
        SELECT f FROM Fanfic f
        JOIN f.tags t
        WHERE f.status = 'APPROVED'
        AND LOWER(t) = LOWER(:tag)
        """)
    Page<Fanfic> findByTag(@Param("tag") String tag, Pageable pageable);

    // Fanfics de uma autora específica
    Page<Fanfic> findByAuthorIdAndStatus(Long authorId, FicStatus status, Pageable pageable);
}
