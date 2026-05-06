package com.nudge.backend.module.user.dto;

import lombok.Data;

@Data
public class UserProfileVO {
    private Long id;
    private String phone;
    private String nickname;
    private Long avatarImageId;
    private String avatarDataUri;
}
