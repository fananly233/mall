package com.easy.mall.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easy.mall.mapper.ProductMapper;
import com.easy.mall.pojo.Product;
import com.easy.mall.pojo.query.ProductQuery;
import com.easy.mall.pojo.vo.ProductVO;
import com.easy.mall.service.IProductService;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author niu
 * @since 2026-08-10
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private RedissonClient redissonClient;

    @Override
    public IPage<ProductVO> list(ProductQuery productQuery) {
        IPage<ProductVO> page = new Page<>(productQuery.getPage(), productQuery.getLimit());

        productMapper.list(page, productQuery);
        return page;
    }

    //使用spring cache做缓存
    @Cacheable(value = "product", key = "#id",sync = true)
    @Override
    public Product selectById(Integer id) {
        return productMapper.selectById(id);
    }


    //分布式锁
    //@Override
    public Product selectById1(Integer id) {
        //1.先去缓存中查找
        Product product=(Product) redisTemplate.opsForValue().get("product_" + id);
        if(ObjectUtils.isEmpty(product)) {
            //锁住当前对象
            redissonClient.getLock("lock").lock();
            try {
                //去缓存中再次确认是不是存在
                product=(Product) redisTemplate.opsForValue().get("product_" + id);
                if(ObjectUtils.isEmpty(product)){//双重检查
                    product = productMapper.selectById(id);
                    redisTemplate.opsForValue().set("product_" + id,product);
                    if(!ObjectUtils.isEmpty(product)){
                        redisTemplate.opsForValue().set("product_" + id,product);
                    }else{
                        //不存在的id，进行攻击，缓存空对象，防止缓存穿透，设置过期时间
                        redisTemplate.opsForValue().set("product_" + id,new Product(),1, TimeUnit.MINUTES);
                    }
                }
            }finally {
                redissonClient.getLock("lock").unlock();
            }

        }
        return product;
    }
    @CacheEvict(value = "productCache", key = "#product.id")
    @Override
    public void update(Product product) {
        productMapper.updateById(product);
    }

    //单例模式锁
    //@Override
    public Product selectById2(Integer id) {
        //1.先去缓存中查找
        Product product=(Product) redisTemplate.opsForValue().get("product_" + id);
        if(ObjectUtils.isEmpty(product)) {
            synchronized (this){//锁住当前对象
                //去缓存中再次确认是不是存在
                product=(Product) redisTemplate.opsForValue().get("product_" + id);
                if(ObjectUtils.isEmpty(product)){//双重检查
                    product = productMapper.selectById(id);
                    redisTemplate.opsForValue().set("product_" + id,product);
                    if(!ObjectUtils.isEmpty(product)){
                        redisTemplate.opsForValue().set("product_" + id,product);
                    }else{
                        //不存在的id，进行攻击，缓存空对象，防止缓存穿透，设置过期时间
                        redisTemplate.opsForValue().set("product_" + id,new Product(),1, TimeUnit.MINUTES);
                    }
                }
            }
        }
        return product;
    }
}
