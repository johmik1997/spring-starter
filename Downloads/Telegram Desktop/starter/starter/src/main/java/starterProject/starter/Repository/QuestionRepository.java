package starterProject.starter.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starterProject.starter.Entity.Question.QuestionEntity;
import starterProject.starter.Enums.Question.QuestionStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {

    Optional<QuestionEntity> findByQuestionUuid(String questionUuid);
    List<QuestionEntity> findByUserId(Long userId);
    List<QuestionEntity> findByUserIdIn(List<Long> userIds);
    List<QuestionEntity> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);
    // Add this method in your repository
    void deleteByQuestionUuid(String questionUuid);

    List<QuestionEntity> findTop5ByUserIdInOrderByCreatedAtDesc(List<Long> userIds);
    long countByCreatedAtBetween(Instant start, Instant end);
    long countByUser_UserUuidAndCreatedAtBetween(String userUuid, Instant start, Instant end);

    long countByUser_UserUuidAndQuestionStatus(String userUuid, QuestionStatus status);



}
