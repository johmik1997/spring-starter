package starterProject.starter.Controller.Drug;


import Utils.Pagination.PaginationUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import starterProject.starter.Dto.Response.Drug.DrugResponse;
import starterProject.starter.Dto.Response.PaginatedResponse.PaginatedResponse;
import starterProject.starter.Service.User.DrugService;
import starterProject.starter.ServiceImpl.DrugExcelService;
import java.util.List;

@RestController
@RequestMapping("Drug")
public class DrugController {

private final DrugService drugService;
    private final DrugExcelService drugExcelService;
public DrugController(DrugService drugService, DrugExcelService drugExcelService){
    this.drugService=drugService;
    this.drugExcelService = drugExcelService;
}
    @GetMapping(path = "/search")
    @PreAuthorize("hasRole('ROLE_search_drug')")
    public List<DrugResponse> searchDrug(@RequestParam("search") String searchKey, @RequestParam(value="page", defaultValue = "1") int page,
                                         @RequestParam(value="limit", defaultValue = "25") int limit){
        return drugService.searchDrugs(searchKey,page,limit);
    }

    @GetMapping(path = "/get/all")
    public PaginatedResponse<DrugResponse> getAllDrug(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value="page", defaultValue = "1") int page,
            @RequestParam(value="limit", defaultValue = "50") int limit,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        Pageable pageable = PaginationUtils.paginateResource(page,limit,sortBy,sortDirection);
        return drugService.getAllDrugs(search,pageable);
    }
    @PostMapping(value = "/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadDrugsExcel(@RequestParam("file") MultipartFile file) {
        try {
            drugExcelService.importDrugsFromExcel(file);
            return ResponseEntity.ok("Drugs imported successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error importing drugs: " + e.getMessage());
        }
    }
}
