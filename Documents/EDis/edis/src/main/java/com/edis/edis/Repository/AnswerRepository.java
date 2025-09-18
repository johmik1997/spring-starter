package com.edis.edis.Repository;

import com.edis.edis.Entity.Answer.AnswerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface AnswerRepository extends JpaRepository<AnswerEntity,Long> {
    long countByCreatedAtBetween(Instant start, Instant end);

    // Count answers for a given user within a date range
    long countByUser_UserUuidAndCreatedAtBetween(String userUuid, Instant start, Instant end);

}
