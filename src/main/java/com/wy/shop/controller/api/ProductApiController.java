package com.wy.shop.controller.api;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wy.shop.entity.Product;
import com.wy.shop.entity.Result;
import com.wy.shop.service.ProductService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductApiController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<PageResult> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "6") Integer size) {

        Page<Product> pageResult = productService.page(
                new Page<>(page, size),
                new QueryWrapper<Product>().eq("status", 1).orderByDesc("create_time")
        );

        // 取封面图 JSON 数组的第一张
        for (Product p : pageResult.getRecords()) {
            String json = p.getCoverImages();
            if (json != null && !json.isEmpty()) {
                List<String> urls = JSON.parseArray(json, String.class);
                if (!urls.isEmpty()) p.setCoverImages(urls.get(0));
            }
        }

        PageResult r = new PageResult();
        r.setList(pageResult.getRecords());
        r.setTotal(pageResult.getTotal());
        r.setHasNext(pageResult.hasNext());
        return Result.success(r);
    }

    @Data
    static class PageResult {
        private List<Product> list;
        private long total;
        private boolean hasNext;
    }
}