package com.example.session10_ex3.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KeeperDTO {

    @NotBlank(message = "Họ tên nhân viên kho không được để trống")
    private String fullName;

    @NotBlank(message = "Mã nhân viên không được để trống")
    private String staffCode;
}
