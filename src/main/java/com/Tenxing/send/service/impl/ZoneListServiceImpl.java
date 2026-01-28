package com.Tenxing.send.service.impl;

import com.Tenxing.send.entity.ZoneListEntity;
import com.Tenxing.send.mapper.ZoneListMapper;
import com.Tenxing.send.service.ZoneListService;
import com.Tenxing.util.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class ZoneListServiceImpl extends BaseServiceImpl<ZoneListMapper, ZoneListEntity> implements ZoneListService {

    @Autowired
    private ZoneListMapper zoneListMapper;



}

