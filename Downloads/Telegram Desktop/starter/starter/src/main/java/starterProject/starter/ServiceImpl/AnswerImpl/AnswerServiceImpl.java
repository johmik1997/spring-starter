package starterProject.starter.ServiceImpl.AnswerImpl;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import starterProject.starter.Dto.Request.Answer.AnswerRequest;
import starterProject.starter.Dto.Response.Answer.AnswerResponse;
import starterProject.starter.Entity.Answer.AnswerEntity;
import starterProject.starter.Entity.Question.QuestionEntity;
import starterProject.starter.Entity.User.UserEntity;
import starterProject.starter.Entity.provider.ProviderEntity;
import starterProject.starter.Enums.Question.QuestionStatus;
import starterProject.starter.Enums.User.UserType;
import starterProject.starter.Repository.UserRepository;
import starterProject.starter.Service.User.NotificationService;
import starterProject.starter.exception.ResourceNotFoundException;
import starterProject.starter.Repository.AnswerRepository;
import starterProject.starter.Repository.QuestionRepository;
import starterProject.starter.Service.User.AnswerService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AnswerServiceImpl implements AnswerService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final NotificationService notificationService;

    public AnswerServiceImpl(UserRepository userRepository,
                             QuestionRepository questionRepository,
                             AnswerRepository answerRepository,
                             NotificationService notificationService
                             ) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.notificationService=notificationService;

    }

    @Override
    public ResponseEntity<?> save(AnswerRequest answerRequest) {
        UserEntity user = userRepository.findByUserUuid(answerRequest.getUserUuid())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with UUID: "));

        QuestionEntity question = questionRepository.findByQuestionUuid(answerRequest.getQuestionUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with UUID: "));
        question.setQuestionStatus(QuestionStatus.ANSWERED);
        questionRepository.save(question);

        ProviderEntity doctorHospital = user.getProvider();

// Get pharmacists in that hospital
        List<UserEntity> doctor = userRepository.findAllByUserTypeAndProvider(UserType.Physician, doctorHospital);

// Notify each pharmacist in the same hospital
        for (UserEntity pharmacist : doctor) {
            notificationService.createNotification(
                    pharmacist.getUserUuid(),
                    "New answer posted by pharmacist. " + user.getFirstName(),
                    question.getQuestionUuid());

        }

        AnswerEntity answer = new AnswerEntity();
        answer.setAnswerDescription(answerRequest.getAnswerDescription());
        answer.setUser(user);
        answer.setQuestion(question);

        MultipartFile file = answerRequest.getAnswerDetailFile();
        if (file != null && !file.isEmpty()) {
            try {
                String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                Path uploadPath = Paths.get(uploadDir + "/answers/");

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                Path filePath = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                answer.setAnswerDetailFilePath(filePath.toString());
            } catch (IOException e) {
                throw new RuntimeException("Failed to store file: " + e.getMessage(), e);
            }
        }

        AnswerEntity savedAnswer = answerRepository.save(answer);

        AnswerResponse response = getAnswerResponse(savedAnswer, user, question);

        return ResponseEntity.ok(response);
    }

    private static AnswerResponse getAnswerResponse(AnswerEntity savedAnswer, UserEntity user, QuestionEntity question) {
        AnswerResponse response = new AnswerResponse();
        response.setAnswerDescription(savedAnswer.getAnswerDescription());
        response.setAnswerDetailFileUrl(savedAnswer.getAnswerDetailFilePath());
        response.setUserUuid(user.getUserUuid());
        response.setQuestionUuid(question.getQuestionUuid());
        response.setAnswerUuid(savedAnswer.getAnswerUuid());
        response.setCreatedAt(String.valueOf(savedAnswer.getCreatedAt()));
        response.setUpdatedAt(String.valueOf(savedAnswer.getUpdatedAt()));
        return response;
    }


    @Override
    public List<AnswerResponse> getAll(){
//           AnswerEntity entity =new AnswerEntity();

            List<AnswerEntity> answers = answerRepository.findAll();

            // Map entities to DTOs
        return answers.stream().map(this::mapToResponse).collect(Collectors.toList());
        }
    private AnswerResponse mapToResponse(AnswerEntity entity) {
        AnswerResponse response = new AnswerResponse();
        BeanUtils.copyProperties(entity,response);
//        response.setAnswerDescription(entity.getAnswerDescription());
//        response.setAnswerUuid(entity.getAnswerUuid());
//        response.setQuestionUuid(entity.getQuestion().getQuestionUuid());
        response.setUserUuid(entity.getUser().getUserUuid());
        if (entity.getAnswerDetailFilePath()!=null) {
            byte[] fileBytes = null;
            try {
                fileBytes = Files.readAllBytes(Paths.get(entity.getAnswerDetailFilePath()));
            } catch (IOException e) {
                throw new RuntimeException("can't read file");
            }
            String base64 = Base64.getEncoder().encodeToString(fileBytes);

            response.setAnswerDetailFileUrl(base64);
        }
        response.setUserUuid(entity.getUser().getUserUuid());
        response.setAnswerGiverFirstName(entity.getUser().getFirstName());

        return response;

    }
}
