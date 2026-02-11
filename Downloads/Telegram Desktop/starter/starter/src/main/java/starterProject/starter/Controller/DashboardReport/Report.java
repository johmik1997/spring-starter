package starterProject.starter.Controller.DashboardReport;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import starterProject.starter.Service.User.ReportService;

@RestController
@RequestMapping("report")
public class Report {

    private final ReportService reportService;

    public Report(ReportService reportService){
        this.reportService=reportService;
    }

    @GetMapping("/")
    public ResponseEntity<?> GenerateReport(){
        return reportService.generateReport();
    }

    @GetMapping("/{userUuid}")
    public ResponseEntity<?> getUserReport(@PathVariable String userUuid){
        return reportService.getUserReport(userUuid);
    }

}
