package com.jingnan.service;

import com.jingnan.common.BusinessException;
import com.jingnan.dao.UserDao;
import com.jingnan.domain.User;
import com.jingnan.web.form.RegisterForm;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 注册 / 登录业务逻辑。
 */
@Service
public class AuthService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        if (userDao.existsByUsername(form.getUsername())) {
            throw new BusinessException("该登录名已被注册，请更换一个");
        }
        if (userDao.existsByEmail(form.getEmail())) {
            throw new BusinessException("该邮箱已被注册，请更换一个");
        }
        User user = new User();
        user.setUsername(form.getUsername());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole("CUSTOMER");
        long id = userDao.insert(user);
        user.setId(id);
        return user;
    }

    public User login(String username, String rawPassword) {
        User user = userDao.findByUsername(username)
                .orElseThrow(() -> new BusinessException("登录名或密码错误"));
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("登录名或密码错误");
        }
        return user;
    }
}


