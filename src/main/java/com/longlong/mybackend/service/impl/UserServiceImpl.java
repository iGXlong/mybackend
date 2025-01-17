package com.longlong.mybackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longlong.mybackend.mapper.UserMapper;
import com.longlong.mybackend.model.entity.User;
import com.longlong.mybackend.service.UserService;
import org.springframework.stereotype.Service;

/**
* @author longlong
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2025-01-17 21:30:25
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService {

}




