package com.exam.api.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserDTO {
    private String username;
    private String password;
    private String realName;
    private String email;
    private String phone;
    private Integer gender;
    private Integer status;
    private List<Long> roleIds;
}