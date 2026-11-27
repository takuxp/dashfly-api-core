package com.dashfly.core.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dashfly.core.domain.User;
import com.dashfly.core.dto.UserDTO;
import com.dashfly.core.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<UserDTO> getUserSummaryList() {
        List<User> users = userRepository.findAll();
        List<UserDTO> dtoList = users.stream()
                                            .map(user -> new UserDTO(
                                                user.getName(),
                                                user.getAddress(),
                                                user.getAddressDetail(),
                                                user.getPhoneNumber(),
                                                user.getBranch(),
                                                user.getDescription(),
                                                user.getRole()
                                            ))
                                            .collect(Collectors.toList());

        return dtoList;
    }
    
}
