package com.Tenxing.send.controller;

import com.Tenxing.util.Func;
import com.Tenxing.util.R;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.Tenxing.send.entity.UserRecordEntity;
import com.Tenxing.send.service.UserRecordService;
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
public class UserRecordController {

    private final UserRecordService userRecordService;

    @GetMapping("/userrecord/query")
    @ApiOperation(value = "查询", notes = "传入参数")
    public R<UserRecordEntity> detail(UserRecordEntity test) {
        UserRecordEntity detail = userRecordService.getById(test.getId());
        return R.data(detail);
    }


    @PostMapping("/userrecord/create")
    @ApiOperation(value = "新增", notes = "传入参数")
    public R create(@Valid @RequestBody UserRecordEntity user) {
        return R.status(userRecordService.save(user));
    }

    @PostMapping("/userrecord/update")
    @ApiOperation(value = "修改", notes = "传入参数")
    public R update(@Valid @RequestBody UserRecordEntity user) {
//        LambdaQueryWrapper <TestTestEntity> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(TestTestEntity::getId,user.getId());
        QueryWrapper<UserRecordEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", user.getId());
        queryWrapper.eq("username", user.getUsername());
        UserRecordEntity one = userRecordService.getOne(queryWrapper);
        if (one != null) {
            return R.status(userRecordService.updateById(user));
        } else {
            return R.fail(300, "用户不存在");
        }
    }

    @PostMapping("/userrecord/remove")
    @ApiOperation(value = "逻辑删除", notes = "传入id")
    public R remove(@RequestBody JSONObject json) {//需要JSON格式
        String id = json.getString("id");
        return R.status(userRecordService.deleteLogic(Func.toLongList(id)));
    }

}

