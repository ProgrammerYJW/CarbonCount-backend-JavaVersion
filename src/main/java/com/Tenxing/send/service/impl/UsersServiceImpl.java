package com.Tenxing.send.service.impl;


import com.Tenxing.send.entity.UsersEntity;
import com.Tenxing.send.mapper.UsersMapper;
import com.Tenxing.send.service.UsersService;
import com.Tenxing.util.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.Tenxing.send.entity.*;
import com.Tenxing.send.service.ZoneListService;

import com.Tenxing.send.mapper.*;
import com.Tenxing.send.mapper.ZoneListMapper;
import com.Tenxing.send.service.*;

import javax.annotation.Resource;

@Service
public class UsersServiceImpl extends BaseServiceImpl<UsersMapper, UsersEntity> implements UsersService {

    @Autowired
    private ZoneListService zoneListService;

    @Resource
    private UsersMapper usersMapper;

    @Resource
    private ZoneListMapper zoneListMapper;

    @Override
    public UsersEntity getUserByUsername(String username) {
        QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username); // 构造查询条件 username = ?
        return usersMapper.selectOne(queryWrapper); // 执行查询并返回单个结果
    }

    @Override
    public boolean saveUser(UsersEntity user) {
        String username = user.getUsername();
        QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);//判断用户名是否与已有的重复
        Integer count = usersMapper.selectCount(queryWrapper);
        if(count==0) {
            int result = usersMapper.insert(user);
            return result > 0;
        }
        else{
            return false;
        }
    }

}
