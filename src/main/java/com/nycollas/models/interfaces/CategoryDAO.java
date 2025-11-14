package com.nycollas.models.interfaces;

import java.util.List;

import com.nycollas.models.Category;

public interface CategoryDAO {
    void createCategory(Category category);
    List<Category> findCategoriesByAccountId(int accountId);
}