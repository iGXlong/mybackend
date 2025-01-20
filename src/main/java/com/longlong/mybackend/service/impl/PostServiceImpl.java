package com.longlong.mybackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longlong.mybackend.common.ErrorCode;
import com.longlong.mybackend.exception.BusinessException;
import com.longlong.mybackend.exception.ThrowUtils;
import com.longlong.mybackend.model.entity.Post;
import com.longlong.mybackend.service.PostService;
import com.longlong.mybackend.mapper.PostMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
* @author longlong
* @description 针对表【post(帖子)】的数据库操作Service实现
* @createDate 2025-01-20 19:49:10
*/
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post>
    implements PostService {

    @Override
    public void validPost(Post post, boolean add) {
        if(post == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        String title = post.getTitle();
        String content = post.getContent();
        String tags = post.getTags();
        if(add){
            ThrowUtils.throwIf(StringUtils.isAnyBlank(title, content, tags), ErrorCode.PARAMS_ERROR, "参数为空");
        }
        // 有参数则校验
        if (StringUtils.isNotBlank(title) && title.length() > 80) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题过长");
        }
        if (StringUtils.isNotBlank(content) && content.length() > 8192) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容过长");
        }
    }
}




