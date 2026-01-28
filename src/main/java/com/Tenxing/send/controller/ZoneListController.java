package com.Tenxing.send.controller;

import com.Tenxing.util.Func;
import com.Tenxing.util.R;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.Tenxing.send.entity.ZoneListEntity;
import com.Tenxing.send.service.ZoneListService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api")
@Api(value = "测试", tags = "测试")
@Slf4j
public class ZoneListController {

    private final ZoneListService zoneListService;

    @GetMapping("/zonelist/query")
    @ApiOperation(value = "查询", notes = "传入参数")
    public R<ZoneListEntity> detail(ZoneListEntity test) {
        ZoneListEntity detail = zoneListService.getById(test.getId());
        return R.data(detail);
    }

    @PostMapping("/zonelist/create")
    @ApiOperation(value = "新增", notes = "传入参数")
    public R create(@Valid @RequestBody ZoneListEntity user) {
        return R.status(zoneListService.save(user));
    }

    @PostMapping("/zonelist/update")
    @ApiOperation(value = "修改", notes = "传入参数")
    public R update(@Valid @RequestBody ZoneListEntity user) {
//        LambdaQueryWrapper <TestTestEntity> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(TestTestEntity::getId,user.getId());
        QueryWrapper<ZoneListEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", user.getId());
        queryWrapper.eq("username", user.getUsername());
        ZoneListEntity one = zoneListService.getOne(queryWrapper);
        if (one != null) {
            return R.status(zoneListService.updateById(user));
        } else {
            return R.fail(300, "用户不存在");
        }
    }

    @PostMapping("/zonelist/remove")
    @ApiOperation(value = "逻辑删除", notes = "传入id")
    public R remove(@RequestBody JSONObject json) {//需要JSON格式
        String id = json.getString("id");
        return R.status(zoneListService.deleteLogic(Func.toLongList(id)));
    }

}

