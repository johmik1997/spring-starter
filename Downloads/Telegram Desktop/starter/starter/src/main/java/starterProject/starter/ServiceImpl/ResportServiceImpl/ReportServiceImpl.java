package starterProject.starter.ServiceImpl.ResportServiceImpl;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import starterProject.starter.Enums.Question.QuestionStatus;
import starterProject.starter.Repository.*;
import starterProject.starter.Service.User.ReportService;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.time.Instant;
import java.time.ZoneId;



@Service
public class ReportServiceImpl implements ReportService {
    private final DrugRepository drugRepository;
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    public ReportServiceImpl(DrugRepository drugRepository, ProviderRepository providerRepository,UserRepository userRepository,QuestionRepository questionRepository, AnswerRepository answerRepository) {
        this.questionRepository=questionRepository;
        this.userRepository = userRepository;
        this.drugRepository = drugRepository;
        this.providerRepository=providerRepository;
        this.answerRepository=answerRepository;
    }

    @Override
    public ResponseEntity<?> generateReport() {
        int drugNumber = drugRepository.findAll().size();
        int providerNumber = providerRepository.findAll().size();
        int userNumber = userRepository.findAll().size();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.with(DayOfWeek.MONDAY).toLocalDate().atStartOfDay();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).toLocalDate().atStartOfDay();

        // Convert LocalDateTime → Instant using system default timezone
        ZoneId zone = ZoneId.systemDefault();
        Instant nowInstant = now.atZone(zone).toInstant();
        Instant startOfDayInstant = startOfDay.atZone(zone).toInstant();
        Instant startOfWeekInstant = startOfWeek.atZone(zone).toInstant();
        Instant startOfMonthInstant = startOfMonth.atZone(zone).toInstant();

        long dailyInquiry = questionRepository.countByCreatedAtBetween(startOfDayInstant, nowInstant);
        long weeklyInquiry = questionRepository.countByCreatedAtBetween(startOfWeekInstant, nowInstant);
        long monthlyInquiry = questionRepository.countByCreatedAtBetween(startOfMonthInstant, nowInstant);

        Map<String, Object> report = new HashMap<>();
        report.put("drugs", drugNumber);
        report.put("providers", providerNumber);
        report.put("users", userNumber);
        report.put("dailyQuestions", dailyInquiry);
        report.put("weeklyQuestions", weeklyInquiry);
        report.put("monthlyQuestions", monthlyInquiry);

        return ResponseEntity.ok(report);
    }
    @Override
    public ResponseEntity<?> getUserReport(String userUuid) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.with(DayOfWeek.MONDAY).toLocalDate().atStartOfDay();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).toLocalDate().atStartOfDay();

        ZoneId zone = ZoneId.systemDefault();
        Instant nowInstant = now.atZone(zone).toInstant();
        Instant startOfDayInstant = startOfDay.atZone(zone).toInstant();
        Instant startOfWeekInstant = startOfWeek.atZone(zone).toInstant();
        Instant startOfMonthInstant = startOfMonth.atZone(zone).toInstant();
        long dailyInquiry = questionRepository.countByUser_UserUuidAndCreatedAtBetween(
                userUuid, startOfDayInstant, nowInstant);
        long weeklyInquiry = questionRepository.countByUser_UserUuidAndCreatedAtBetween(
                userUuid, startOfWeekInstant, nowInstant);


        long monthlyInquiry = questionRepository.countByUser_UserUuidAndCreatedAtBetween(
                userUuid, startOfMonthInstant, nowInstant);

        long pendingInquiry = questionRepository.countByUser_UserUuidAndQuestionStatus(
                userUuid, QuestionStatus.PENDING);

        long dailyAnswer = answerRepository.countByUser_UserUuidAndCreatedAtBetween(
                userUuid, startOfDayInstant, nowInstant);

        long weeklyAnswer = answerRepository.countByUser_UserUuidAndCreatedAtBetween(
                userUuid, startOfWeekInstant, nowInstant);

        long monthlyAnswer = answerRepository.countByUser_UserUuidAndCreatedAtBetween(
                userUuid, startOfMonthInstant, nowInstant);


        Map<String, Object> report = new HashMap<>();
        report.put("userUuid", userUuid);
        report.put("dailyQuestions", dailyInquiry);
        report.put("weeklyQuestions", weeklyInquiry);
        report.put("dailyAnswers", dailyAnswer);
        report.put("weeklyAnswers", weeklyAnswer);
        report.put("monthlyAnswers", monthlyAnswer);
        report.put("monthlyQuestions", monthlyInquiry);
        report.put("pendingQuestions", pendingInquiry);

        return ResponseEntity.ok(report);
    }


}
