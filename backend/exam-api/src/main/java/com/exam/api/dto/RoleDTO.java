package com.exam.api.dto;

import lombok.Data;

@Data
public class RoleDTO {
    private String roleName;
    private String roleKey;
    private String description;
    private Integer status;
}