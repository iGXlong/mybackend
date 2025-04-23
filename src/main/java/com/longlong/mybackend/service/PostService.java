package com.longlong.mybackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longlong.mybackend.model.dto.post.PostQueryRequest;
import com.longlong.mybackend.model.entity.Post;
import com.longlong.mybackend.model.vo.PostVO;

import javax.servlet.http.HttpServletRequest;

/**
* @author longlong
* @description 针对表【post(帖子)】的数据库操作Service
* @createDate 2025-01-20 19:49:10
*/
public interface PostService extends IService<Post> {

    /**
     * 校验帖子
     *
     * @param post 帖子
     * @param add  true : 创建帖子时校验 false : 更新帖子时校验
     */
    void validPost(Post post, boolean add);

    /**
     * 根据 post 获取 postVO
     *
     * @param post 帖子
     * @param request 用户信息
     * @return 帖子VO
     */
    PostVO getPostVO(Post post, HttpServletRequest request);

    /**
     * 获取查询条件
     *
     * @param postQueryRequest 查询请求
     * @return QueryWrapper
     */
    QueryWrapper<Post> getQueryWrapper(PostQueryRequest postQueryRequest);

    /**
     * 根据 postPage 获取 postVOPage
     *
     * @param postPage 帖子分页
     * @param request 用户信息
     * @return 帖子VO分页
     */
    Page<PostVO> getPostVOPage(Page<Post> postPage, HttpServletRequest request);
}
