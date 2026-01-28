package com.Tenxing.send.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.Tenxing.util.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;


@Data
@TableName("UserRecord")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "测试表", description = "测试表")
public class UserRecordEntity extends BaseEntity{

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户名")
    private String username;

    private String activityType;

    private String activityValue;

    @ApiModelProperty(value = "是否删除")
    private String is_deleted;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}

