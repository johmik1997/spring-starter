package com.edis.edis.Service.User;

import com.edis.edis.Dto.Response.Drug.DrugResponse;
import com.edis.edis.Dto.Response.PaginatedResponse.PaginatedResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DrugService {
    List<DrugResponse> searchDrugs(String searchKey, int page, int limit);
    PaginatedResponse<DrugResponse> getAllDrugs(String search, Pageable pageable);
}
