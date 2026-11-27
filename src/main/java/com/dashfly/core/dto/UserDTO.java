package com.dashfly.core.dto;

import com.dashfly.core.domain.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private String name;
    private String address;
    private String addressDetail;
    private String phoneNumber;
    private String description;
    private String branch;
    private Role role;
}
