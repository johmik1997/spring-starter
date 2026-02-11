package starterProject.starter.Service.User;

import org.springframework.http.ResponseEntity;

public interface ReportService {
    public ResponseEntity<?> generateReport();
    public ResponseEntity<?> getUserReport(String userUuid);
}
