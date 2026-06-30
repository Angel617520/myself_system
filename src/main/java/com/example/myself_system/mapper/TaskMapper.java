package com.example.myself_system.mapper;
import com.example.myself_system.entity.TaskItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TaskMapper {
    int insert(TaskItem taskItem);
    int update(TaskItem taskItem);
    int deleteById(@Param("id") long id,@Param("userId")long userId);
    TaskItem findById(@Param("id") long id,@Param("userId")long userId);
    long count(@Param("keyword") String keyword, @Param("state") Integer state,@Param("priority") Integer priority,@Param("userId")long userId);
    List<TaskItem> page(@Param("keyword") String keyword,@Param("state") Integer state,@Param("offset") Integer offset, @Param("pageSize") Integer pageSize,@Param("priority") Integer priority,@Param("userId")long userId);
}
