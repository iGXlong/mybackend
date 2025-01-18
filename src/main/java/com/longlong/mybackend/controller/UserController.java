package com.longlong.mybackend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.longlong.mybackend.common.BaseResponse;
import com.longlong.mybackend.common.ResultUtils;
import com.longlong.mybackend.model.dto.user.UserAddRequest;
import com.longlong.mybackend.common.DeleteRequest;
import com.longlong.mybackend.model.dto.user.UserQueryRequest;
import com.longlong.mybackend.model.dto.user.UserUpdateRequest;
import com.longlong.mybackend.model.entity.User;
import com.longlong.mybackend.model.vo.UserVO;
import com.longlong.mybackend.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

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

    // ============ 增删改查 start ============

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

    /**
     * 根据id获取用户（仅管理员）
     *
     * @param id
     * @param request
     * @return
     */
    @GetMapping("/get")
    public BaseResponse<User> getUserById(long id, HttpServletRequest request) {
        if (id <= 0) {
            // 异常处理
        }
        User user = userService.getById(id);
        if(user == null){
            // 异常处理
        }
        return ResultUtils.success(user);
    }

    /**
     * 根据id获取用户包装类
     *
     * @param id
     * @param request
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<UserVO> getUserVOById(long id, HttpServletRequest request) {
        BaseResponse<User> response = getUserById(id, request);
        User user = response.getData();
        UserVO userVO = userService.getUserVO(user);
        return ResultUtils.success(userVO);
    }

    /**
     * 分页获取用户列表（仅管理员）
     *
     * @param userQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page")
    public BaseResponse<Page<User>> listUserByPage(@RequestBody UserQueryRequest userQueryRequest, HttpServletRequest request) {
        long current = userQueryRequest.getCurrent();
        long size = userQueryRequest.getPageSize();
        Page<User> userPage = userService.page(new Page<>(current, size), userService.getQueryWrapper(userQueryRequest));
        return ResultUtils.success(userPage);
    }

    /**
     * 分页获取用户包装类列表（仅管理员）
     *
     * @param userQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<UserVO>> listUserVOByPage(@RequestBody UserQueryRequest userQueryRequest, HttpServletRequest request) {
        if(userQueryRequest == null){
            // 异常处理
        }
        long current = userQueryRequest.getCurrent();
        long size = userQueryRequest.getPageSize();
        // 限制爬虫
        if (size > 20) {
            // 异常处理
        }
        Page<User> userPage = userService.page(new Page<>(current, size), userService.getQueryWrapper(userQueryRequest));
        List<UserVO> userVO = userService.getUserVO(userPage.getRecords());
        Page<UserVO> userVOPage = new Page<>(current,size,userPage.getTotal());
        userVOPage.setRecords(userVO);
        return ResultUtils.success(userVOPage);
    }

    // ============ 增删改查 end ============



}
