package com.flashsale.system.users.mapper.impl;

import com.flashsale.system.users.dto.UserDTO;
import com.flashsale.system.users.enity.UserEntity;

import java.util.List;

public interface UserMapperImpl {
    public UserDTO toDto(UserEntity entity);
    public UserEntity toEntity(UserDTO dto);

}
