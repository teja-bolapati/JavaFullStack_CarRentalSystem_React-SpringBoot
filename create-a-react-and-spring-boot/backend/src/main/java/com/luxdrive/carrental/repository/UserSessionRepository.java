package com.luxdrive.carrental.repository;

import com.luxdrive.carrental.domain.UserSession;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByToken(String token);

    @Query("select session from UserSession session join fetch session.user where session.token = :token")
    Optional<UserSession> findByTokenWithUser(@Param("token") String token);
}
