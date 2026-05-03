package com.flashsale.system.users.service;

import com.flashsale.system.users.dto.UserDTO;
import com.flashsale.system.users.enity.UserEntity;
import com.flashsale.system.users.mapper.UserMapper;
import com.flashsale.system.users.repository.UserRepository;
import com.flashsale.system.users.service.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserServiceImpl {
    private final UserRepository repo;
    private final UserMapper mapper;

    @Override
    public List<UserDTO> getListUser() {
        List<UserEntity> listUser = repo.findAll();
        List<UserDTO> result = listUser.stream()
                        .map(mapper::toDto)
                                .toList();

        log.info("Số lượng user: {}", listUser.size());
        log.info("Dữ liệu: {}", listUser);
        return result;
    }
}
