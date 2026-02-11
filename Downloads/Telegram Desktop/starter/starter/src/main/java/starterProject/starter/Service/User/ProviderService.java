package starterProject.starter.Service.User;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import starterProject.starter.Dto.Request.Provider.CreateProviderRequest;
import starterProject.starter.Dto.Response.PaginatedResponse.PaginatedResponse;
import starterProject.starter.Dto.Response.Provider.ProviderResponse;

import javax.naming.NameAlreadyBoundException;

public interface ProviderService {


    ResponseEntity<?> Save(CreateProviderRequest providerRequest) throws NameAlreadyBoundException;
    PaginatedResponse<ProviderResponse> findAllProviders(String search, Pageable pageable);
//    static ResponseEntity<?> UpdateProvider(String ProviderUuid);
    ProviderResponse getProvider(String ProviderUuid);
}
