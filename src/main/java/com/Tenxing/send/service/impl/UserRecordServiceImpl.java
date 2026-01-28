package com.Tenxing.send.service.impl;

import com.Tenxing.send.entity.UserRecordEntity;
import com.Tenxing.send.mapper.UserRecordMapper;
import com.Tenxing.send.service.UserRecordService;
import com.Tenxing.util.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class UserRecordServiceImpl extends BaseServiceImpl<UserRecordMapper, UserRecordEntity> implements UserRecordService {

    @Autowired
    private UserRecordMapper userRecordMapper;



}

