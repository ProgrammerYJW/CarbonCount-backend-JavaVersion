package com.Tenxing.send.controller;

import com.Tenxing.util.Func;
import com.Tenxing.util.R;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.Tenxing.send.entity.UsersEntity;
import com.Tenxing.send.service.UsersService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@RestController
@AllArgsConstructor
@RequestMapping("/api")
@Api(value = "测试", tags = "测试")
@Slf4j
public class UsersController {

    private final UsersService usersService;

    @GetMapping("/users/query")
    @ApiOperation(value = "查询", notes = "传入参数")
    public R<UsersEntity> detail(UsersEntity test) {
        UsersEntity detail = usersService.getById(test.getId());
        return R.data(detail);
    }

    @PostMapping("/users/create")
    @ApiOperation(value = "新增", notes = "传入参数")
    public R create(@Valid @RequestBody UsersEntity user) {
        return R.status(usersService.saveUser(user));
    }

    @PostMapping("/users/update")
    @ApiOperation(value = "修改", notes = "传入参数")
    public R update(@Valid @RequestBody UsersEntity user) {
//        LambdaQueryWrapper <TestTestEntity> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(TestTestEntity::getId,user.getId());
        QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", user.getId());
        queryWrapper.eq("username", user.getUsername());
        UsersEntity one = usersService.getOne(queryWrapper);
        if (one != null) {
            return R.status(usersService.updateById(user));
        } else {
            return R.fail(300, "用户不存在");
        }
    }

    @PostMapping("/users/remove")
    @ApiOperation(value = "逻辑删除", notes = "传入id")
    public R remove(@RequestBody JSONObject json) {//需要JSON格式
        String id = json.getString("id");
        return R.status(usersService.deleteLogic(Func.toLongList(id)));
    }

    @PostMapping("/users/login")
    public Map<String, Object> login(
            @Valid @RequestBody UsersEntity userentity) {
        String UserNameFromRequest = userentity.getUsername();
        String PasswordFromRequest = userentity.getPassword();
        UsersEntity user = usersService.getUserByUsername(UserNameFromRequest);
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            String password = ResponseEntity.ok(user).getBody().getPassword();
            if (PasswordFromRequest.equals(password)) {
                result.put("success", "登录成功");
                return result;
            } else {
                result.put("fail", "密码错误，请重试");
                return result;
            }
        } else {
            result.put("fail", "请先注册");
            return result;
        }
    }

}
