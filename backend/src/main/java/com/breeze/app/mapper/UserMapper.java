package com.breeze.app.mapper;

import com.breeze.app.pojo.User;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

public interface UserMapper {

    int deleteByPrimaryKey(Integer id);

    int insert(User row);

    User selectByPrimaryKey(Integer id);
    User selectByPhone(String phone);

    List<User> selectAll();

    int updateByPrimaryKey(User row);
}