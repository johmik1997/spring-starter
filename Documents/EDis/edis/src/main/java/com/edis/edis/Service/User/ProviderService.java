package com.edis.edis.Service.User;

import com.edis.edis.Dto.Request.Provider.CreateProviderRequest;
import com.edis.edis.Dto.Response.PaginatedResponse.PaginatedResponse;
import com.edis.edis.Dto.Response.Provider.ProviderResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;


import javax.naming.NameAlreadyBoundException;

public interface ProviderService {


    ResponseEntity<?> Save(CreateProviderRequest providerRequest) throws NameAlreadyBoundException;
    PaginatedResponse<ProviderResponse> findAllProviders(String search, Pageable pageable);
//    static ResponseEntity<?> UpdateProvider(String ProviderUuid);
    ProviderResponse getProvider(String ProviderUuid);
}
