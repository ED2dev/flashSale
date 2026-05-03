package com.flashsale.system.users.mapper;

import com.flashsale.system.users.dto.UserDTO;
import com.flashsale.system.users.enity.UserEntity;
import com.flashsale.system.users.mapper.impl.UserMapperImpl;
import org.springframework.stereotype.Component;

@Component
public class UserMapper implements UserMapperImpl {
    @Override
    public UserDTO toDto(UserEntity entity) {
        UserDTO result = UserDTO.builder()
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .full_name(entity.getFull_name())
                .role(entity.getRole())
                .build();
        return result;
    }

    @Override
    public UserEntity toEntity(UserDTO dto) {

        return null;
    }
}
