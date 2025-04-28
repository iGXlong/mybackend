package com.longlong.mybackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longlong.mybackend.common.ErrorCode;
import com.longlong.mybackend.constant.ThumbConstant;
import com.longlong.mybackend.exception.BusinessException;
import com.longlong.mybackend.model.entity.Post;
import com.longlong.mybackend.model.entity.PostThumb;
import com.longlong.mybackend.model.entity.User;
import com.longlong.mybackend.service.PostService;
import com.longlong.mybackend.service.PostThumbService;
import com.longlong.mybackend.mapper.PostThumbMapper;
import org.springframework.aop.framework.AopContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author longlong
 * @description 针对表【post_thumb(帖子点赞)】的数据库操作Service实现
 * @createDate 2025-04-23 09:36:47
 */
@Service
public class PostThumbServiceImpl extends ServiceImpl<PostThumbMapper, PostThumb>
        implements PostThumbService {

    @Resource
    @Lazy
    private PostService postService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public int doPostThumb(long postId, User loginUser) {
        // 判断实体是否存在，根据类别获取实体
        Post post = postService.getById(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "帖子不存在");
        }
        long userId = loginUser.getId();
        // 每个用户串行点赞
        // 锁必须要包裹住事务方法
        synchronized (String.valueOf(userId).intern()) {
            // 获取当前类的代理对象
            PostThumbService postThumbService = (PostThumbService) AopContext.currentProxy();
            return postThumbService.doPostThumbInner(userId, postId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int doPostThumbInner(long userId, long postId) {
        boolean exists = this.hasThumb(postId, userId);
        boolean result;
        if (exists) {
            // 更新点赞表
            Object o = redisTemplate.opsForHash().get(ThumbConstant.USER_THUMB_KEY_PREFIX + userId, String.valueOf(postId));
            Long thumbId = Long.valueOf(String.valueOf(o));
            boolean remove = this.removeById(thumbId);
            // 更新帖子表 点赞数 - 1
             result = postService.update()
                    .eq("id", postId)
                    .gt("thumbNum", 0)
                    .setSql("thumbNum = thumbNum - 1")
                    .update();
            // 点赞记录从 redis 删除
            if(remove && result){
                redisTemplate.opsForHash().delete(ThumbConstant.USER_THUMB_KEY_PREFIX + userId, String.valueOf(postId));
            }
            return result ? -1 : 0;
        } else {
            // 更新点赞表
            PostThumb postThumb = new PostThumb();
            postThumb.setUserId(userId);
            postThumb.setPostId(postId);
            boolean save = this.save(postThumb);

            // 更新帖子表 点赞数 + 1
            result = postService.update()
                    .eq("id", postId)
                    .setSql("thumbNum = thumbNum + 1")
                    .update();
            // 点赞记录存入 redis
            if(save && result){
                redisTemplate.opsForHash().put(ThumbConstant.USER_THUMB_KEY_PREFIX + userId, String.valueOf(postId), String.valueOf(postThumb.getId()));
            }
            return result ? 1 : 0;

        }
    }

    @Override
    public Boolean hasThumb(long postId, long userId) {
        return redisTemplate.opsForHash().hasKey(ThumbConstant.USER_THUMB_KEY_PREFIX + userId, String.valueOf(postId));
    }
}




