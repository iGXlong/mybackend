package com.longlong.mybackend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longlong.mybackend.common.ErrorCode;
import com.longlong.mybackend.constant.CommonConstant;
import com.longlong.mybackend.constant.ThumbConstant;
import com.longlong.mybackend.exception.BusinessException;
import com.longlong.mybackend.exception.ThrowUtils;
import com.longlong.mybackend.mapper.PostThumbMapper;
import com.longlong.mybackend.model.dto.post.PostQueryRequest;
import com.longlong.mybackend.model.entity.Post;
import com.longlong.mybackend.model.entity.PostThumb;
import com.longlong.mybackend.model.entity.User;
import com.longlong.mybackend.model.vo.PostVO;
import com.longlong.mybackend.model.vo.UserVO;
import com.longlong.mybackend.service.PostService;
import com.longlong.mybackend.mapper.PostMapper;
import com.longlong.mybackend.service.PostThumbService;
import com.longlong.mybackend.service.UserService;
import com.longlong.mybackend.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author longlong
* @description 针对表【post(帖子)】的数据库操作Service实现
* @createDate 2025-01-20 19:49:10
*/
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post>
    implements PostService {

    @Resource
    private UserService userService;

    @Resource
    @Lazy
    private PostThumbService postThumbService;

    @Resource
    private PostThumbMapper postThumbMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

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

    @Override
    public PostVO getPostVO(Post post, HttpServletRequest request) {
        // 将post 转 postVO
        PostVO postVO = PostVO.objToVo(post);
        long postId = post.getId();
        // 补充 帖子作者信息
        Long userId = post.getUserId();
        User user = userService.getById(userId);
        UserVO userVO = userService.getUserVO(user);
        postVO.setUser(userVO);
        // 补充 已登录用户的点赞状态和收藏状态
        User loginUser = userService.getLoginUserPermitNull(request);
        if (loginUser != null) {
            // 查 redis 判断登录用户是否点赞
            postVO.setHasThumb(postThumbService.hasThumb(postId,loginUser.getId()));
            // todo 查收藏表判断登录用户是否收藏
        }
        return postVO;
    }

    @Override
    public QueryWrapper<Post> getQueryWrapper(PostQueryRequest postQueryRequest) {
        QueryWrapper<Post> queryWrapper = new QueryWrapper<>();
        if (postQueryRequest == null) {
            return queryWrapper;
        }
        String searchText = postQueryRequest.getSearchText();
        String sortField = postQueryRequest.getSortField();
        String sortOrder = postQueryRequest.getSortOrder();
        Long id = postQueryRequest.getId();
        String title = postQueryRequest.getTitle();
        String content = postQueryRequest.getContent();
        List<String> tagList = postQueryRequest.getTags();
        Long userId = postQueryRequest.getUserId();
        Long notId = postQueryRequest.getNotId();
        // 拼接查询条件
        // 从标题和内容中查找
        if (StringUtils.isNotBlank(searchText)) {
            queryWrapper.and(qw -> qw.like("title", searchText).or().like("content", searchText));
        }
        // 从标题中查找
        queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
        // 从内容中查找
        queryWrapper.like(StringUtils.isNotBlank(content), "content", content);
        // 从标签中查找
        if (CollUtil.isNotEmpty(tagList)) {
            for (String tag : tagList) {
                queryWrapper.like("tags", "\"" + tag + "\"");
            }
        }
        queryWrapper.ne(ObjectUtils.isNotEmpty(notId), "id", notId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public Page<PostVO> getPostVOPage(Page<Post> postPage, HttpServletRequest request) {
        List<Post> postList = postPage.getRecords();
        Page<PostVO> postVOPage = new Page<>(postPage.getCurrent(), postPage.getSize(), postPage.getTotal());
        if (CollUtil.isEmpty(postList)) {
            return postVOPage;
        }
        // 1. 关联查询用户信息
        Set<Long> userIdSet = postList.stream().map(Post::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));
        // 2. 已登录，获取用户点赞、收藏状态
        Map<Long, Boolean> postIdHasThumbMap = new HashMap<>();
        Map<Long, Boolean> postIdHasFavourMap = new HashMap<>();
        User loginUser = userService.getLoginUserPermitNull(request);
        if (loginUser != null) {
            List<Object> postIdList = postList.stream().map(post -> post.getId().toString()).collect(Collectors.toList());
            loginUser = userService.getLoginUser(request);
            // 查 redis 获取点赞
            long userid = loginUser.getId();
            // 查询 redis 中 以 ThumbConstant.USER_THUMB_KEY_PREFIX + userid 为 key 的值 并将结果存入 postIdList
            List<Object> thumbList = redisTemplate.opsForHash().multiGet(ThumbConstant.USER_THUMB_KEY_PREFIX + userid, postIdList);
            for (int i = 0; i < postIdList.size(); i++) {
                postIdHasThumbMap.put(Long.valueOf((String) postIdList.get(i)), thumbList.get(i) != null);
            }
            // todo 获取收藏
        }
        // 填充信息
        List<PostVO> postVOList = postList.stream().map(post -> {
            PostVO postVO = PostVO.objToVo(post);
            Long userId = post.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            postVO.setUser(userService.getUserVO(user));
            postVO.setHasThumb(postIdHasThumbMap.getOrDefault(post.getId(), false));
            postVO.setHasFavour(postIdHasFavourMap.getOrDefault(post.getId(), false));
            return postVO;
        }).collect(Collectors.toList());
        postVOPage.setRecords(postVOList);
        return postVOPage;
    }
}




