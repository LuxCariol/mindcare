package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.Article;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;

public interface ArticleService extends IService<Article> {
    Page<Article> getPublishedPage(int page, int size, String category);
    Article getArticleDetail(Long id);
}
