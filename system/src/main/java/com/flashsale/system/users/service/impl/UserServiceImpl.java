package com.flashsale.system.users.service.impl;

import com.flashsale.system.users.dto.UserDTO;
import com.flashsale.system.users.enity.UserEntity;

import java.util.List;

public interface UserServiceImpl {
    public List<UserDTO> getListUser();
}
