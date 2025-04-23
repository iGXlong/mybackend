package com.longlong.mybackend.model.dto.postthumb;

import lombok.Data;

import java.io.Serializable;

/**
 *
 * 点赞请求
 *
 * @author longlong
 * @date 2025/4/23
 */
@Data
public class PostThumbAddRequest implements Serializable {

    /**
     * 帖子 id
     */
    private Long postId;

    private static final long serialVersionUID = 1L;

}
