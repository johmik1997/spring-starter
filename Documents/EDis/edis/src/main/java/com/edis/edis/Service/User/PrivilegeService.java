package com.edis.edis.Service.User;

import com.edis.edis.Dto.Request.Role.PrivilegeRequest;
import com.edis.edis.Dto.Response.MessageResponse;
import com.edis.edis.Dto.Response.Role.PrivilegeMyResponse;
import com.edis.edis.Dto.Response.Role.PrivilegeResponse;
import org.springframework.http.ResponseEntity;



public interface PrivilegeService {
    PrivilegeResponse createPrivilege(PrivilegeRequest privilegeRequest);
    ResponseEntity<MessageResponse> updatePrivilege(String privilegeUuid, PrivilegeRequest privilegeRequest);
    ResponseEntity<?> deletePrivilege(String privilegeUuid);
    PrivilegeResponse getPrivilege(String privilegeUuid);
    PrivilegeMyResponse getPrivileges(int page, int limit, String searchKey);

}

