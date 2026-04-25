package com.garbage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.User;

import java.math.BigDecimal;

public interface UserService extends IService<User> {
    
    User getUserById(Long id);
    
    boolean updatePoints(Long userId, BigDecimal points, int type);
    
    BigDecimal getUserPoints(Long userId);
}
