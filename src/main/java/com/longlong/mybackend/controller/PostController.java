package com.longlong.mybackend.controller;

import cn.hutool.json.JSONUtil;
import com.longlong.mybackend.annotation.AuthCheck;
import com.longlong.mybackend.common.BaseResponse;
import com.longlong.mybackend.common.DeleteRequest;
import com.longlong.mybackend.common.ErrorCode;
import com.longlong.mybackend.common.ResultUtils;
import com.longlong.mybackend.exception.BusinessException;
import com.longlong.mybackend.exception.ThrowUtils;
import com.longlong.mybackend.model.dto.post.PostAddRequest;
import com.longlong.mybackend.model.dto.post.PostEditRequest;
import com.longlong.mybackend.model.dto.post.PostUpdateRequest;
import com.longlong.mybackend.model.entity.Post;
import com.longlong.mybackend.model.entity.User;
import com.longlong.mybackend.model.enums.UserRoleEnum;
import com.longlong.mybackend.service.PostService;
import com.longlong.mybackend.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 帖子接口
 *
 * @author longlong
 */
@RestController
@RequestMapping("/post")
public class PostController {

    @Resource
    private PostService postService;

    @Resource
    private UserService userService;


    //============== 仅管理员 start ====================


    /**
     * 更新帖子
     *
     * @param postUpdateRequest 参数信息
     * @param request 请求
     * @return 是否更新成功
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = "admin")
    public BaseResponse<Boolean> updatePost(@RequestBody PostUpdateRequest postUpdateRequest, HttpServletRequest request) {
        //1. 参数校验
        if (postUpdateRequest == null || postUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //2. 业务处理
        // 判断帖子是否存在
        Post oldPost = postService.getById(postUpdateRequest.getId());
        ThrowUtils.throwIf(oldPost == null, ErrorCode.PARAMS_ERROR, "帖子不存在");
        Post post = new Post();
        BeanUtils.copyProperties(postUpdateRequest, post);
        // 参数格式转换
        List<String> tags = postUpdateRequest.getTags();
        if(tags != null){
            post.setTags(JSONUtil.toJsonStr(tags));
        }
        // 校验帖子
        postService.validPost(post,false);
        // 更新帖子
        boolean result = postService.updateById(post);
        //3. 返回结果
        return ResultUtils.success(result);
    }

    //============== 仅管理员 end ====================

    //============== 所有用户 start ====================


    /**
     * 创建帖子
     *
     * @param postAddRequest 参数信息
     * @param request 请求
     * @return 帖子 id
     */
    @PostMapping("/add")
    public BaseResponse<Long> addPost(@RequestBody PostAddRequest postAddRequest, HttpServletRequest request) {
        //1. 参数校验
        if (postAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Post post = new Post();
        BeanUtils.copyProperties(postAddRequest, post);
        // 参数格式转换
        List<String> tags = postAddRequest.getTags();
        if(tags != null){
            post.setTags(JSONUtil.toJsonStr(tags));
        }
        //2. 业务处理
        // 校验帖子
        postService.validPost(post,true);
        // 填充其他字段
        User loginUser = userService.getLoginUser(request);
        post.setUserId(loginUser.getId());
        post.setFavourNum(0);
        post.setThumbNum(0);
        // 保存帖子
        boolean result = postService.save(post);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        //3. 返回结果
        return ResultUtils.success(post.getId());
    }


    /**
     * 删除帖子
     * 仅 管理员 和 帖子作者 可用
     *
     * @param deleteRequest 参数信息
     * @param request 请求
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deletePost(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        //1. 参数校验
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //2. 业务处理
        // 检查登录状态
        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null,ErrorCode.NOT_LOGIN_ERROR);
        // 检查帖子是否存在
        Post post = postService.getById(deleteRequest.getId());
        ThrowUtils.throwIf(post == null, ErrorCode.PARAMS_ERROR, "帖子不存在");
        // 检查是否为 管理员 或 帖子作者
        ThrowUtils.throwIf(!loginUser.getId().equals(post.getUserId()) && !"admin".equals(loginUser.getUserRole()), ErrorCode.NO_AUTH_ERROR);
        // 删除帖子
        boolean result = postService.removeById(deleteRequest.getId());
        //3. 返回结果
        return ResultUtils.success(result);
    }

    /**
     * 编辑帖子
     * 仅 管理员 和 帖子作者 可用
     */
    @PostMapping("/edit")
    public BaseResponse<Boolean> editPost(@RequestBody PostEditRequest postEditRequest, HttpServletRequest request) {
        //1. 参数校验
        if (postEditRequest == null || postEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //2. 业务处理
        // 检查登录状态
        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null,ErrorCode.NOT_LOGIN_ERROR);
        // 判断是否为帖子作者 或 管理员
        Post oldPost = postService.getById(postEditRequest.getId());
        if(!oldPost.getUserId().equals(loginUser.getId()) && !UserRoleEnum.ADMIN.getValue().equals(loginUser.getUserRole())){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 获取参数内容
        Post post = new Post();
        BeanUtils.copyProperties(postEditRequest, post);
        // 参数格式转换
        List<String> tags = postEditRequest.getTags();
        if(tags != null){
            post.setTags(JSONUtil.toJsonStr(tags));
        }
        // 校验帖子
        postService.validPost(post,false);
        // 更新帖子
        boolean result = postService.updateById(post);
        //3. 返回结果
        return ResultUtils.success(result);
    }


    //============== 所有用户 end ====================




}
