package com.longlong.mybackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longlong.mybackend.model.entity.PostFavour;
import com.longlong.mybackend.service.PostFavourService;
import com.longlong.mybackend.mapper.PostFavourMapper;
import org.springframework.stereotype.Service;

/**
* @author longlong
* @description 针对表【post_favour(帖子收藏)】的数据库操作Service实现
* @createDate 2025-04-23 09:32:55
*/
@Service
public class PostFavourServiceImpl extends ServiceImpl<PostFavourMapper, PostFavour>
    implements PostFavourService{

}




