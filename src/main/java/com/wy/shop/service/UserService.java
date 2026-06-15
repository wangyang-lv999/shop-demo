package com.wy.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wy.shop.entity.User;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface UserService extends IService<User> {
    User login(String username, String password);
    boolean register(User user);
    void updateProfile(User user, MultipartFile avatarFile) throws IOException;
}
