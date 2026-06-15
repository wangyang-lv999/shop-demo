package com.wy.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wy.shop.entity.Product;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

public interface ProductService extends IService<Product> {
    List<Product> getHomeProducts();                        // 首页展示用
    Product getProductDetail(Long id);                     // 商品详情页
    String uploadCover(MultipartFile file) throws IOException; // 上传商品封面，返回访问URL
}
