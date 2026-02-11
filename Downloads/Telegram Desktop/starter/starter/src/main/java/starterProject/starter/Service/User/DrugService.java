package starterProject.starter.Service.User;

import org.springframework.data.domain.Pageable;
import starterProject.starter.Dto.Response.Drug.DrugResponse;
import starterProject.starter.Dto.Response.PaginatedResponse.PaginatedResponse;

import java.util.List;

public interface DrugService {
    List<DrugResponse> searchDrugs(String searchKey, int page, int limit);
    PaginatedResponse<DrugResponse> getAllDrugs(String search, Pageable pageable);
}
