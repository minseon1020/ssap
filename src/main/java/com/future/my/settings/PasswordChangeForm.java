package com.future.my.settings;

import lombok.Data;

@Data
public class PasswordChangeForm {
    private String currentPassword;
    private String newPassword;
    private String newPasswordConfirm;
}