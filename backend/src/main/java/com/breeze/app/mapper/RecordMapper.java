package com.breeze.app.mapper;

import com.breeze.app.pojo.Record;
import java.util.List;

public interface RecordMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(Record row);

    Record selectByPrimaryKey(Integer id);

    List<Record> selectAll(Boolean imgFlag);

    int updateByPrimaryKey(Record row);
}