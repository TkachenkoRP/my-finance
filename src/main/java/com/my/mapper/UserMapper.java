/*\n * Copyright 2025\n */
package com.my.mapper;

import com.my.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    User copyUser(User sourceUser);
}
