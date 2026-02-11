package starterProject.starter.Service.User;

import org.springframework.http.ResponseEntity;
import starterProject.starter.Dto.Request.Role.PrivilegeRequest;
import starterProject.starter.Dto.Response.MessageResponse;
import starterProject.starter.Dto.Response.Role.PrivilegeMyResponse;
import starterProject.starter.Dto.Response.Role.PrivilegeResponse;


public interface PrivilegeService {
    PrivilegeResponse createPrivilege(PrivilegeRequest privilegeRequest);
    ResponseEntity<MessageResponse> updatePrivilege(String privilegeUuid, PrivilegeRequest privilegeRequest);
    ResponseEntity<?> deletePrivilege(String privilegeUuid);
    PrivilegeResponse getPrivilege(String privilegeUuid);
    PrivilegeMyResponse getPrivileges(int page, int limit, String searchKey);

}

