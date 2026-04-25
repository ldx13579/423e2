package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.User;
import com.garbage.mapper.UserMapper;
import com.garbage.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User getUserById(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePoints(Long userId, BigDecimal points, int type) {
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, userId);
        
        if (type == 1) {
            wrapper.setSql("points = points + " + points);
        } else if (type == 2) {
            wrapper.setSql("points = points - " + points);
        }
        
        return this.update(wrapper);
    }

    @Override
    public BigDecimal getUserPoints(Long userId) {
        User user = this.getById(userId);
        return user != null ? user.getPoints() : BigDecimal.ZERO;
    }
}
