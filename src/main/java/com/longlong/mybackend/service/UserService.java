package com.longlong.mybackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longlong.mybackend.model.dto.user.UserQueryRequest;
import com.longlong.mybackend.model.entity.User;
import com.longlong.mybackend.model.vo.UserVO;

import java.util.List;

/**
* @author longlong
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2025-01-17 21:30:25
*/
public interface UserService extends IService<User> {

    /**
     * 获取脱敏的用户信息
     *
     * @param user
     * @return
     */
    UserVO getUserVO(User user);

    /**
     * 获取脱敏的用户信息列表
     *
     * @param userList
     * @return
     */
    List<UserVO> getUserVO(List<User> userList);

    /**
     * 获取查询条件
     *
     * @param userQueryRequest
     * @return
     */
    QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest);

}
