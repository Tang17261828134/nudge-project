package com.nudge.backend.module.admin.dto;

import lombok.Data;
import java.util.List;

@Data
public class UpdateAdminRequest {
    private String realName;
    private String email;
    private String phone;
}
