package com.jingnan.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册表单（服务端校验）。
 */
public class RegisterForm {

    @NotBlank(message = "请输入登录名")
    @Pattern(regexp = "^[A-Za-z0-9_]{3,20}$", message = "登录名需为 3-20 位字母、数字或下划线")
    private String username;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 32, message = "密码长度需为 6-32 位")
    private String password;

    @NotBlank(message = "请再次输入密码")
    private String confirmPassword;

    @NotBlank(message = "请输入昵称")
    @Size(max = 32, message = "昵称最多 32 个字符")
    private String nickname;

    @NotBlank(message = "请输入邮箱")
    @Email(message = "请输入正确的邮箱地址")
    @Size(max = 120, message = "邮箱过长")
    private String email;

    @Pattern(regexp = "^$|^1\\d{10}$", message = "请输入 11 位手机号")
    private String phone;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}


