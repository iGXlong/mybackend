package com.longlong.mybackend.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 删除请求
 *
 * @author longlong
 */
@Data
public class DeleteRequest implements Serializable {


    private Long id;

    private static final long serialVersionUID = 1L;
}