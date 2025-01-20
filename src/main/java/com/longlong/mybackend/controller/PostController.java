package com.longlong.mybackend.controller;

import cn.hutool.json.JSONUtil;
import com.longlong.mybackend.common.BaseResponse;
import com.longlong.mybackend.common.ErrorCode;
import com.longlong.mybackend.common.ResultUtils;
import com.longlong.mybackend.exception.BusinessException;
import com.longlong.mybackend.exception.ThrowUtils;
import com.longlong.mybackend.model.dto.post.PostAddRequest;
import com.longlong.mybackend.model.entity.Post;
import com.longlong.mybackend.model.entity.User;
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

}
