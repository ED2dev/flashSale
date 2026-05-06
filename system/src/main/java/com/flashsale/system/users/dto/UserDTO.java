package com.flashsale.system.users.dto;

import com.flashsale.system.common.Enum.RoleEnum;
import com.flashsale.system.common.entity.BaseDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserDTO extends BaseDTO {
    private String email;
    private String full_name;
    private String phone;
    private RoleEnum role;
}
