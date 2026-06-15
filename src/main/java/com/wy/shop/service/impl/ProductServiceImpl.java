package com.wy.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wy.shop.config.FileUploadProperties;
import com.wy.shop.entity.Product;
import com.wy.shop.mapper.ProductMapper;
import com.wy.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl
        extends ServiceImpl<ProductMapper, Product>
        implements ProductService {

    @Autowired
    private FileUploadProperties properties;

    @Override
    public List<Product> getHomeProducts() {
        return list(new QueryWrapper<Product>()
                .eq("status", 1)
                .orderByDesc("create_time")
                .last("LIMIT 6"));
    }

    @Override
    public Product getProductDetail(Long id) {
        return lambdaQuery()
                .eq(Product::getProductId, id)
                .eq(Product::getStatus, 1)
                .one();
    }

    @Override
    public String uploadCover(MultipartFile file) throws IOException {
        String original = file.getOriginalFilename();
        String ext = (original != null && original.contains("."))
                ? original.substring(original.lastIndexOf(".") + 1).toLowerCase()
                : "jpg";
        String fileName = UUID.randomUUID() + "." + ext;
        String dir = properties.getBasePath() + "product/";
        new File(dir).mkdirs();
        file.transferTo(new File(dir + fileName));
        return properties.getUrlPrefix() + "product/" + fileName;
    }
}
