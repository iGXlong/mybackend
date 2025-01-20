package com.longlong.mybackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longlong.mybackend.model.entity.Post;
import com.longlong.mybackend.service.PostService;
import com.longlong.mybackend.mapper.PostMapper;
import org.springframework.stereotype.Service;

/**
* @author longlong
* @description 针对表【post(帖子)】的数据库操作Service实现
* @createDate 2025-01-20 19:49:10
*/
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post>
    implements PostService {

}




