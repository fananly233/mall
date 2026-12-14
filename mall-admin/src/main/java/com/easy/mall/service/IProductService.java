package com.easy.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easy.mall.pojo.Product;
import com.easy.mall.pojo.query.ProductQuery;
import com.easy.mall.pojo.vo.ProductVO;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author niu
 * @since 2026-08-10
 */
public interface IProductService extends IService<Product> {

    IPage<ProductVO> list(ProductQuery productQuery);

    Product selectById(Integer id);

    Product selectById1(Integer id);

    void update(Product product);
}
