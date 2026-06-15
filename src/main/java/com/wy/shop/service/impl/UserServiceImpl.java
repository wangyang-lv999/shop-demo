package com.wy.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wy.shop.config.FileUploadProperties;
import com.wy.shop.entity.User;
import com.wy.shop.mapper.UserMapper;
import com.wy.shop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private FileUploadProperties properties;

    @Override
    public User login(String username, String password) {
        User user = getOne(new QueryWrapper<User>()
                .eq("username", username)
                .eq("password", password));
        if (user == null) throw new RuntimeException("用户名或密码错误");
        if (user.getStatus() != 1) throw new RuntimeException("账号已禁用");
        return user;
    }

    @Override
    public boolean register(User user) {
        long count = count(new QueryWrapper<User>().eq("username", user.getUsername()));
        if (count > 0) throw new RuntimeException("用户名已存在");
        user.setStatus(1);
        return save(user);
    }

    @Override
    public void updateProfile(User user, MultipartFile avatarFile) throws IOException {
        if (avatarFile != null && !avatarFile.isEmpty()) {
            String url = uploadFile(avatarFile, "avatar");
            user.setAvatar(url);
        }
        updateById(user);
    }

    // 通用文件上传：保存到 basePath/subDir/ 目录，返回访问 URL
    private String uploadFile(MultipartFile file, String subDir) throws IOException {
        String ext = getExt(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "." + ext;
        String dir = properties.getBasePath() + subDir + "/";
        new File(dir).mkdirs();
        file.transferTo(new File(dir + fileName));
        return properties.getUrlPrefix() + subDir + "/" + fileName;
    }

    private String getExt(String filename) {
        if (filename == null || !filename.contains(".")) return "jpg";
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}
