/*\n * Copyright 2025\n */
package com.my.mapper;

import com.my.model.TransactionCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TransactionCategoryMapper {
    TransactionCategoryMapper INSTANCE = Mappers.getMapper(TransactionCategoryMapper.class);

    TransactionCategory copyTransactionCategory(TransactionCategory transactionCategory);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    void updateTransactionCategory(
            TransactionCategory sourceUser, @MappingTarget TransactionCategory targetUser);
}
