package com.longlong.mybackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.longlong.mybackend.model.entity.Post;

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
}
