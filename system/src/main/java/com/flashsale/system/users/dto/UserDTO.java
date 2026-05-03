package com.flashsale.system.users.dto;

import com.flashsale.system.global.Enum.Auth_provider;
import com.flashsale.system.global.Enum.RoleEnum;
import com.flashsale.system.global.entity.BaseDTO;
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
