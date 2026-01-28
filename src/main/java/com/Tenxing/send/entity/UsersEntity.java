
package com.Tenxing.send.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.Tenxing.util.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;


@Data
@TableName("users")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "测试表", description = "测试表")
public class UsersEntity extends BaseEntity{

	private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户名")
	private String username;

	@ApiModelProperty(value = "密码")
	private String password;

    @ApiModelProperty(value = "性别")
    private String email;

    @ApiModelProperty(value = "学号")
    private String phonenumber;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "是否删除")
    private String is_deleted;

    private String authority;
}


