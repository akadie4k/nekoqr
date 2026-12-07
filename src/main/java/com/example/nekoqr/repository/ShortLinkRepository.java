package com.example.nekoqr.repository;

import com.example.nekoqr.entity.ShortLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ShortLinkRepository extends JpaRepository<ShortLink, Long> {

    Optional<ShortLink> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    // Adds 1 to click_count
    // Only counts links that are active and not expired.
    @Modifying
    @Query("""
        UPDATE ShortLink s
        SET s.clickCount = s.clickCount + 1
        WHERE s.shortCode = :code
            AND s.isActive = true
            AND (s.expiresAt IS NULL OR s.expiresAt > :now)
    """)
    int incrementClickCount(@Param("code") String code, @Param("now") LocalDateTime now);

}
