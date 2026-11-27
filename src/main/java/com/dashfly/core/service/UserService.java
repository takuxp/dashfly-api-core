package com.dashfly.core.service;

import java.util.List;

import com.dashfly.core.dto.UserDTO;

public interface UserService {
    List<UserDTO> getUserSummaryList();
}
