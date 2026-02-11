package starterProject.starter.ServiceImpl.QuestionServiceImpl;

import org.springframework.beans.BeanUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import starterProject.starter.Dto.Request.Question.AcademicQuestionRequest;
import starterProject.starter.Dto.Request.Question.QuestionRequest;
import starterProject.starter.Dto.Response.Answer.AnswerResponse;
import starterProject.starter.Dto.Response.Question.AcademicQuestionResponse;
import starterProject.starter.Dto.Response.Question.QuestionResponse;
import starterProject.starter.Entity.Answer.AnswerEntity;
import starterProject.starter.Entity.Notification.NotificationEntity;
import starterProject.starter.Entity.Question.QuestionEntity;
import starterProject.starter.Entity.User.UserEntity;
import starterProject.starter.Entity.provider.ProviderEntity;
import starterProject.starter.Enums.User.UserType;
import starterProject.starter.Repository.ProviderRepository;
import starterProject.starter.Repository.QuestionRepository;
import starterProject.starter.Repository.UserRepository;
import starterProject.starter.Service.User.NotificationService;
import starterProject.starter.Service.User.NotificationServices;
import starterProject.starter.Service.User.QuestionService;
import starterProject.starter.exception.ResourceNotFoundException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionServiceImpl implements QuestionService {
   private final QuestionRepository questionRepository;
   private final UserRepository userRepository;
   private final ProviderRepository providerRepository;
   private final NotificationService notificationService;
   private final NotificationServices notificationServices;

    public QuestionServiceImpl(QuestionRepository questionRepository, UserRepository userRepository, ProviderRepository providerRepository, NotificationService notificationService, NotificationServices notificationServices) {
        this.questionRepository=questionRepository;
        this.userRepository=userRepository;
        this.providerRepository=providerRepository;
        this.notificationService=notificationService;
        this.notificationServices=notificationServices;
    }




    @Override
    public ResponseEntity<?> Save(QuestionRequest questionRequest){
        UserEntity user = userRepository.findByUserUuid(questionRequest.getUserUuid())
                .orElseThrow(() -> new ResourceNotFoundException("user not Found!"));
        QuestionEntity question=new QuestionEntity();
        question.setUser(user);

// Get the hospital the doctor works at
        ProviderEntity doctorHospital = user.getProvider();

// Get pharmacists in that hospital
        List<UserEntity> pharmacists = userRepository.findAllByUserTypeAndProvider(UserType.Pharmacist, doctorHospital);

// Notify each pharmacist in the same hospital

        BeanUtils.copyProperties(questionRequest,question);
        QuestionEntity savedQuestion = questionRepository.save(question);
        QuestionResponse response = mapToResponse(savedQuestion); 

        for (UserEntity pharmacist : pharmacists) {
            NotificationEntity notificationEntity= notificationService.createNotification(
                    pharmacist.getUserUuid(),
                    "New question posted by Dr. " + user.getFirstName(),
                    question.getQuestionUuid());
            notificationServices.sendNotification(
                    pharmacist.getUserUuid(),
                    "New question posted by Dr. " + user.getFirstName(),
                    savedQuestion.getQuestionUuid()
            );

        }
        return ResponseEntity.ok(response);
    }

    @Override

    public List<QuestionResponse> getQuestion (String userUuid){
        UserEntity user = userRepository.findByUserUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<QuestionEntity> questions = questionRepository.findByUserId(user.getId());

        // Map entities to DTOs
        return questions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private QuestionResponse mapToResponse(QuestionEntity entity) {
        QuestionResponse response = new QuestionResponse();

        response.setQuestionUuid(entity.getQuestionUuid());
        response.setDescription(entity.getDescription());
        response.setQuestionStatus(entity.getQuestionStatus());
        response.setPatientAge(entity.getPatientAge());
        response.setPatientType(entity.getPatientType());
        response.setPatientGender(entity.getPatientGender());
        response.setWeight(entity.getWeight());
        response.setDiagnosis(entity.getDiagnosis());
        response.setCurrentMedication(entity.getCurrentMedication());
        response.setConcurrentMedication(entity.getConcurrentMedication());
        response.setAllergies(entity.getAllergies());
        response.setOtherInformation(entity.getOtherInformation());
        response.setResponseUrgency(entity.getResponseUrgency());
        response.setUserUuid(entity.getUser().getUserUuid());
        response.setFirstName(entity.getUser().getFirstName());


        if (entity.getAnswer() != null) {
            AnswerResponse answerResponse = getAnswerResponse(entity);

            response.setAnswer(answerResponse);
        }

        // Set userUuid from user entity
        response.setUserUuid(entity.getUser().getUserUuid());

        // Assuming you have audit fields as Date or LocalDateTime;
        response.setCreatedAt(String.valueOf(entity.getCreatedAt()));
        response.setUpdatedAt(String.valueOf(entity.getUpdatedAt()));

        return response;
    }

    private static AnswerResponse getAnswerResponse(QuestionEntity entity) {
        AnswerEntity answer = entity.getAnswer();
        AnswerResponse answerResponse = new AnswerResponse();
        answerResponse.setAnswerUuid(answer.getAnswerUuid());
        answerResponse.setAnswerDescription(answer.getAnswerDescription());
        if (answer.getAnswerDetailFilePath()!=null) {
            byte[] fileBytes = null;
            try {
                fileBytes = Files.readAllBytes(Paths.get(answer.getAnswerDetailFilePath()));
            } catch (IOException e) {
                throw new RuntimeException("can't read file");
            }
            String base64 = Base64.getEncoder().encodeToString(fileBytes);

            answerResponse.setAnswerDetailFileUrl(base64);
        }
//        answerResponse.setAnswerDetailFileUrl(answerResponse.getAnswerDetailFileUrl());
        answerResponse.setAnswerGiverFirstName(answer.getUser().getFirstName());
        answerResponse.setUserUuid(answer.getUser().getUserUuid());
        answerResponse.setCreatedAt(answer.getCreatedAt().toString());
        answerResponse.setUpdatedAt(answer.getUpdatedAt().toString());
        return answerResponse;
    }

    @Override
    public List<QuestionResponse> getUserWithSameProviderQuestion(String userUuid) {

        // 1. Get the current user
        UserEntity user = userRepository.findByUserUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 2. Get the provider they belong to
        ProviderEntity provider = providerRepository.findById(user.getProvider().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

        // ✅ 3. Get all users under that provider
        List<UserEntity> usersInSameProvider = userRepository.findAllByProviderId(provider.getId());

        // 4. Extract their user IDs
        List<Long> userIds = usersInSameProvider.stream()
                .map(UserEntity::getId)
                .toList();

        // 5. Fetch all questions created by users with those IDs
        List<QuestionEntity> questions = questionRepository.findByUserIdIn(userIds);

        // 6. Map each question to a response DTO
        return questions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    @Override
    public List<QuestionResponse> getUserWithSameProviderQuestionRecent(String userUuid) {
        // 1. Get the current user
        UserEntity user = userRepository.findByUserUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 2. Get the provider they belong to
        ProviderEntity provider = providerRepository.findById(user.getProvider().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

        // 3. Get all users under that provider
        List<UserEntity> usersInSameProvider = userRepository.findAllByProviderId(provider.getId());

        // 4. Extract their user IDs
        List<Long> userIds = usersInSameProvider.stream()
                .map(UserEntity::getId)
                .toList();

        // 5. Fetch the 5 most recent questions posted by users in the same provider
        List<QuestionEntity> questions = questionRepository.findTop5ByUserIdInOrderByCreatedAtDesc(userIds);

        // 6. Map each question to a response DTO
        return questions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionResponse> getRecentQuestions(String userUuid) {

        UserEntity user = userRepository.findByUserUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 2. Get top 3 recent questions by user
        List<QuestionEntity> questions = questionRepository.findTop5ByUserIdOrderByCreatedAtDesc(user.getId());

        // 3. Map to response DTOs
        return questions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
   private QuestionResponse mapToQuestionResponse(QuestionEntity question) {
        QuestionResponse response = new QuestionResponse();
        response.setQuestionUuid(question.getQuestionUuid());
        response.setQuestionStatus(question.getQuestionStatus());
        response.setFirstName(question.getUser().getFirstName());
        response.setDescription(question.getDescription());
        response.setCreatedAt(String.valueOf(question.getCreatedAt()));
        // Add more fields if needed
        return response;
    }
@Override
public QuestionResponse getQuestionDetail(String questionUuid){
    QuestionEntity question= questionRepository.findByQuestionUuid(questionUuid)
            .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

   return new QuestionResponse(
            question.getQuestionUuid(),
            question.getDescription(),
            question.getAnswer(),
            question.getUser().getFirstName(),
            question.getAllergies(),
            question.getCurrentMedication(),
            question.getResponseUrgency(),
            question.getPatientAge(),
            question.getDiagnosis(),
            question.getPatientAge(),
            question.getPatientGender(),
           question.getOtherInformation(),
            question.getWeight());

}
@Override
    public ResponseEntity<?> deleteQuestion(String questionUuid){
    QuestionEntity question= questionRepository.findByQuestionUuid(questionUuid)
            .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
    questionRepository.delete(question);
     return ResponseEntity.ok("Question Deleted successfully");
}
    @Override
    public QuestionResponse updateQuestion(String questionUuid, QuestionRequest questionRequest) {
        // 1. Retrieve the existing question or throw exception
        QuestionEntity question = questionRepository.findByQuestionUuid(questionUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        // 2. Update fields
        question.setDescription(questionRequest.getDescription());
        question.setQuestionStatus(questionRequest.getQuestionStatus());
        question.setPatientAge(questionRequest.getPatientAge());
        question.setPatientGender(questionRequest.getPatientGender());
        question.setPatientType(questionRequest.getPatientType());
        question.setWeight(questionRequest.getWeight());
        question.setDiagnosis(questionRequest.getDiagnosis());
        question.setCurrentMedication(questionRequest.getCurrentMedication());
        question.setConcurrentMedication(questionRequest.getConcurrentMedication());
        question.setAllergies(questionRequest.getAllergies());
        question.setOtherInformation(questionRequest.getOtherInformation());
        question.setResponseUrgency(questionRequest.getResponseUrgency());

        // (Optional) update updatedAt manually if not handled by JPA @PreUpdate
//        question.setUpdatedAt(LocalDate.now());

        // 3. Save the updated entity
        QuestionEntity updatedQuestion = questionRepository.save(question);
        // 4. Return mapped response
        return mapToResponse(updatedQuestion);
    }

    @Override
    public AcademicQuestionResponse createAcademicQuestion(String userUuid, AcademicQuestionRequest academicQuestionRequest) {
        // Find the user (doctor)
        UserEntity user = userRepository.findByUserUuid(userUuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not Found!"));

        // Create question
        QuestionEntity question = new QuestionEntity();
        question.setQuestionStatus(academicQuestionRequest.getQuestionStatus());
        question.setDescription(academicQuestionRequest.getDescription());
        question.setResponseUrgency(academicQuestionRequest.getResponseUrgency());
        question.setUser(user);

        // Get the hospital the doctor works at
        ProviderEntity doctorHospital = user.getProvider();

        // Get pharmacists in that hospital
        List<UserEntity> pharmacists = userRepository.findAllByUserTypeAndProvider(UserType.Pharmacist, doctorHospital);

        // Save the question
        QuestionEntity savedQuestion = questionRepository.save(question);

        // Notify pharmacists
        for (UserEntity pharmacist : pharmacists) {
            notificationService.createNotification(
                    pharmacist.getUserUuid(),
                    "New academic question posted by Dr. " + user.getFirstName(),
                    savedQuestion.getQuestionUuid()
            );

        }

        // Map to AcademicQuestionResponse and return
        return mapToAcademicResponse(savedQuestion, user);
    }
    private AcademicQuestionResponse mapToAcademicResponse(QuestionEntity question, UserEntity user) {
        AcademicQuestionResponse response = new AcademicQuestionResponse();
        response.setCreatedAt(question.getCreatedAt().toString());
        response.setUpdatedAt(question.getUpdatedAt().toString());
        response.setFirstName(user.getFirstName());
        response.setDescription(question.getDescription());
        response.setQuestionStatus(question.getQuestionStatus());
        response.setResponseUrgency(question.getResponseUrgency());

        // If question already has an answer, map it too
        if (question.getAnswer() != null) {
            AnswerResponse answerResponse = new AnswerResponse();
            answerResponse.setAnswerDescription(question.getAnswer().getAnswerDescription());
            answerResponse.setAnswerGiverFirstName(question.getAnswer().getUser().getFirstName());
            response.setAnswer(answerResponse);
        }

        return response;
    }

}