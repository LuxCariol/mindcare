package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    @Select("SELECT * FROM article WHERE status = 'published' AND deleted = 0 ORDER BY create_time DESC")
    List<Article> findPublished();

    @Select("SELECT * FROM article WHERE category = #{category} AND status = 'published' AND deleted = 0 ORDER BY create_time DESC")
    List<Article> findByCategory(String category);
}
