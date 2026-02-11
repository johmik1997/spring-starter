package starterProject.starter.ServiceImpl.ProviderServiceImpl;

import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import starterProject.starter.Dto.Request.Provider.CreateProviderRequest;
import starterProject.starter.Dto.Response.PaginatedResponse.PaginatedResponse;
import starterProject.starter.Dto.Response.Provider.ProviderResponse;
import starterProject.starter.Entity.provider.ProviderEntity;
import starterProject.starter.Repository.ProviderRepository;
import starterProject.starter.Service.User.ProviderService;
import starterProject.starter.exception.EmailAlreadyExists;
import starterProject.starter.exception.InvalidPhoneException;
import starterProject.starter.exception.ResourceNotFoundException;

import javax.naming.NameAlreadyBoundException;
import java.util.List;
import java.util.UUID;

@Service
public class ProviderServiceImpl implements ProviderService {
    private final ProviderRepository providerRepository;

    public ProviderServiceImpl(ProviderRepository providerRepository){
        this.providerRepository=providerRepository;
    }

    @Override
    public ResponseEntity<?> Save(CreateProviderRequest providerRequest) throws NameAlreadyBoundException {
        if (providerRepository.existsByEmail(providerRequest.getEmail())) {
            throw new EmailAlreadyExists("Email is already in use");
        }
        if (providerRepository.existsByName(providerRequest.getName())) {
            throw new NameAlreadyBoundException("This hospital name already exists");
        }
        if (providerRepository.existsByPhoneNumber(providerRequest.getPhoneNumber())) {
            throw new InvalidPhoneException("Phone is already in use");
        }

        ProviderEntity provider = new ProviderEntity();
        BeanUtils.copyProperties(providerRequest, provider);

        // Ensure UUID is generated (if not set by default constructor)
        if (provider.getProviderUuid() == null || provider.getProviderUuid().isEmpty()) {
            provider.setProviderUuid(UUID.randomUUID().toString());
        }

        ProviderEntity savedProvider = providerRepository.save(provider);
        ProviderResponse response = mapToProviderResponse(savedProvider);
        return ResponseEntity.ok(response);
    }



    @Override
    public PaginatedResponse<ProviderResponse> findAllProviders(String search, Pageable pageable) {
        return search != null ? getAllProvidersWithSearch(search,pageable) :
                getAllProviders(pageable);
    }

    private PaginatedResponse<ProviderResponse> getAllProviders(Pageable pageable) {

        Page<ProviderEntity> providers = providerRepository.findAll(pageable);

        List<ProviderResponse> ProviderResponses = providers.stream().
                map(this::mapToProviderResponse)
                .toList();

        return new PaginatedResponse<>(
                ProviderResponses,
                providers.getTotalElements(),
                providers.getTotalPages(),
                providers.getNumber(),
                providers.getSize()
        );
    }

    private PaginatedResponse<ProviderResponse> getAllProvidersWithSearch(String search, Pageable pageable) {
        Page<ProviderEntity> provider = providerRepository.findAllByNameContaining(search,pageable);

        List<ProviderResponse> providerResponses = provider.stream().
                map(this::mapToProviderResponse)
                .toList();

        return new PaginatedResponse<>(
                providerResponses,
                provider.getTotalElements(),
                provider.getTotalPages(),
                provider.getNumber(),
                provider.getSize()
        );
    }


    private ProviderResponse mapToProviderResponse(ProviderEntity provider){
        var response = new ProviderResponse();
        BeanUtils.copyProperties(provider, response);
        return response;
    }

@Override
    public ProviderResponse getProvider(String ProviderUuid){
    ProviderEntity provider = providerRepository.findByProviderUuid(ProviderUuid)
            .orElseThrow(() -> new ResourceNotFoundException("Provider not found!"));

    ProviderResponse providerResponse = new ProviderResponse();
    BeanUtils.copyProperties(provider, providerResponse);

    return providerResponse;
}

//    @Override
//    public ResponseEntity<?> UpdateProvider(String ProviderUuid) {
//        return ResponseEntity.ok("this fif the update field"+ProviderUuid);
//
//    }
}
