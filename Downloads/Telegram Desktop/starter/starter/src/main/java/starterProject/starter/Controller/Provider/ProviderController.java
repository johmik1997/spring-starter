package starterProject.starter.Controller.Provider;


import Utils.Pagination.PaginationUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import starterProject.starter.Dto.Request.Provider.CreateProviderRequest;
import starterProject.starter.Dto.Response.PaginatedResponse.PaginatedResponse;
import starterProject.starter.Dto.Response.Provider.ProviderResponse;
import starterProject.starter.Service.User.ProviderService;

import javax.naming.NameAlreadyBoundException;
import javax.validation.Valid;

@RestController
@RequestMapping("/provider")
public class ProviderController {
    private final ProviderService providerService;

    public ProviderController(ProviderService providerService){
        this.providerService=providerService;
    }
@PostMapping("/create")
    public ResponseEntity<?> createProvider(@Valid @RequestBody CreateProviderRequest createProviderRequest) throws NameAlreadyBoundException {
      return   providerService.Save(createProviderRequest);
}
@GetMapping("/list/all")
    public PaginatedResponse<ProviderResponse> findAllProviders(
            @RequestParam (value = "search" , required = false) String search,
    @RequestParam(value = "page", defaultValue = "1") int page,
    @RequestParam(value = "limit", defaultValue = "25") int limit,
    @RequestParam(defaultValue = "id") String sortBy,
    @RequestParam(defaultValue = "desc") String sortDirection
                                   ){
        Pageable pageable = PaginationUtils.paginateResource(page,limit,sortBy,sortDirection);
        return providerService.findAllProviders(search,pageable);
    }
    @GetMapping(path = "/{providerUuid}")
//    @PreAuthorize("hasRole('ROLE_read_user')")
    public ProviderResponse getProvider(@RequestBody String providerUuid) {
        return providerService.getProvider(providerUuid);

    }
//@PutMapping("/update/{providerUuid")
//    public ResponseEntity<?> updateProvider(String providerUuid){
//        return  ProviderService.UpdateProvider(providerUuid);
//}
}
