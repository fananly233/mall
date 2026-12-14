package com.easy.mall.controller;

import com.easy.mall.util.AliOSSUtil;
import com.easy.mall.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
public class UploadController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @RequestMapping("/upload")
    public Result upload(MultipartFile file) {
        //06baaff712554d4dabcd0a60933c1661
        String uuid = UUID.randomUUID().toString().replace("-", "");
        //a.png
        String filename = file.getOriginalFilename();
        //.png
        String extension = filename.substring(filename.lastIndexOf("."));
        //06baaff712554d4dabcd0a60933c1661.png
        String newFilename = uuid + extension;
        //1.本地上传
//        String filePath = "D:\\mypic\\" + newFilename;
//        try {
//            file.transferTo(new File(filePath));
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        //2.阿里云OSS上传
        String url = "";
        try {
            url = AliOSSUtil.uploadFile(newFilename, file.getInputStream());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //3.将上传的图片名称保存到Redis中
        redisTemplate.opsForSet().add("uploadImage", url);
        return Result.ok("上传成功", url);
    }

    public static void main(String[] args) {
        String uuid = UUID.randomUUID().toString();
        System.out.println(uuid);
        //4281f461-9216-4c2f-a16e-220c2683b695
        System.out.println(uuid.replace("-", ""));
        //06baaff712554d4dabcd0a60933c1661
    }
}
