package com.longlong.mybackend.controller;

import com.longlong.mybackend.common.BaseResponse;
import com.longlong.mybackend.common.ResultUtils;
import com.longlong.mybackend.model.dto.user.UserAddRequest;
import com.longlong.mybackend.common.DeleteRequest;
import com.longlong.mybackend.model.dto.user.UserUpdateRequest;
import com.longlong.mybackend.model.entity.User;
import com.longlong.mybackend.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 用户接口
 *
 * @author longlong
 */
@RestController
@RequestMapping("/user")
public class UserController {


    @Resource
    private UserService userService;

    // 增删改查

    /**
     * 创建用户
     *
     * @param userAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest, HttpServletRequest request) {
        if (userAddRequest == null) {
            // 异常处理
        }
        User user = new User();
        BeanUtils.copyProperties(userAddRequest, user);

        // 默认密码 12345678
        String defaultPassword = "12345678";
        String encryptPassword = DigestUtils.md5DigestAsHex(("long" + defaultPassword).getBytes());
        user.setUserPassword(encryptPassword);

        boolean result = userService.save(user);
        if(!result){
            // 异常处理
        }
        return ResultUtils.success(user.getId());
    }

    /**
     * 删除用户
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            // 异常处理
        }
        boolean result = userService.removeById(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 更新用户
     *
     * @param userUpdateRequest
     * @param request
     * @return
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest, HttpServletRequest request) {
        if (userUpdateRequest == null || userUpdateRequest.getId() == null) {
            // 异常处理
        }
        User user = new User();
        BeanUtils.copyProperties(userUpdateRequest, user);
        boolean result = userService.updateById(user);
        if(!result){
            // 异常处理
        }
        return ResultUtils.success(result);
    }






}
