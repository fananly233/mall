package com.easy.mall.job;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.easy.mall.constant.RedisConstants;
import com.easy.mall.util.AliOSSUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Set;

@Configuration
public class DeleteImageJob {
    @Autowired
    private RedisTemplate redisTemplate;

    @Scheduled(cron = "0 0/2 * * * ?")
    public void deleteImage() {
        System.out.println("DeleteImageJob.deleteImage");
        //根据Redis中保存的两个set集合进行差值计算，获得垃圾图片名称集合
        Set<String> set = redisTemplate.opsForSet().difference(RedisConstants.UPLOAD_IMAGE, RedisConstants.UPLOAD_IMAGE_TO_DB);
        if (!CollectionUtils.isEmpty(set)) {
            for (String url : set) {
                //删除阿里云oss中垃圾图片
                AliOSSUtil.deleteFile(url);
                System.out.println("删除图片：" + url);
            }
            //删除Redis中图片
            redisTemplate.delete(RedisConstants.UPLOAD_IMAGE);
            redisTemplate.delete(RedisConstants.UPLOAD_IMAGE_TO_DB);
        }

    }
}