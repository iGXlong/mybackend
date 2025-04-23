package com.longlong.mybackend.service;

import com.longlong.mybackend.model.entity.PostThumb;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longlong.mybackend.model.entity.User;

/**
 * @author longlong
 * @description 针对表【post_thumb(帖子点赞)】的数据库操作Service
 * @createDate 2025-04-23 09:36:47
 */
public interface PostThumbService extends IService<PostThumb> {

    /**
     * 点赞
     *
     * @param postId    帖子id
     * @param loginUser 登录用户
     * @return -1 0 1 表示 取消点赞、点赞失败、点赞成功
     */
    int doPostThumb(long postId, User loginUser);

    /**
     * 帖子点赞（内部方法 用于更新数据库）
     * 事务方法 如果报错 事务将回滚
     *
     * @param userId 用户id
     * @param postId 帖子id
     * @return -1 0 1 表示 取消点赞、点赞失败、点赞成功
     */
    int doPostThumbInner(long userId, long postId);

    /**
     * 是否 已点赞
     *
     * @param postId 帖子id
     * @param userId 用户id
     * @return true/false
     */
    Boolean hasThumb(long postId, long userId);

}
