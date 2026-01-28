
package com.Tenxing.send.service;


import com.Tenxing.send.entity.UsersEntity;
import com.Tenxing.util.BaseService;


public interface UsersService extends BaseService<UsersEntity> {

    public UsersEntity getUserByUsername(String username);

    public boolean saveUser(UsersEntity user);
}



