package com.easy.mall.service.impl;

import com.easy.mall.pojo.OperLog;
import com.easy.mall.mapper.OperLogMapper;
import com.easy.mall.service.IOperLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 操作日志记录 服务实现类
 * </p>
 *
 * @author niu
 * @since 2026-12-11
 */
@Service
public class OperLogServiceImpl extends ServiceImpl<OperLogMapper, OperLog> implements IOperLogService {

}
