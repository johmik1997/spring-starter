package starterProject.starter.Service.User;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import starterProject.starter.Dto.Request.Role.RoleRequest;
import starterProject.starter.Dto.Request.Role.RoleUpdateRequest;
import starterProject.starter.Dto.Response.PaginatedResponse.PaginatedResponse;
import starterProject.starter.Dto.Response.Role.RoleResponse;

public interface RoleService {
    RoleResponse createRole(RoleRequest roleRequest);
    ResponseEntity<?> updateRole(String roleUuid, @Valid RoleUpdateRequest roleUpdateRequest);
    ResponseEntity<?> deleteRole(String roleString);
    RoleResponse getRole(String roleUuid);
    PaginatedResponse<RoleResponse> findAllRoles(String search, Pageable pageable);
}
