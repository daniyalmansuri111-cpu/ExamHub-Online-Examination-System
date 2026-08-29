package ExamHub.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ExamHub.entity.Category;
import ExamHub.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> getActiveCategories() {
        return categoryRepository.findAll()
                .stream()
                .filter(Category::isActive)
                .toList();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));
    }

    public Category createCategory(Category category) {

        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new IllegalArgumentException(
                    "Category already exists"
            );
        }

        return categoryRepository.save(category);
    }

    public Category updateCategory(Long id, Category updatedCategory) {

        Category existing = getById(id);

        existing.setName(updatedCategory.getName());
        existing.setDescription(updatedCategory.getDescription());
        existing.setIcon(updatedCategory.getIcon());
        existing.setActive(updatedCategory.isActive());

        return categoryRepository.save(existing);
    }

    public void deleteCategory(Long id) {
        Category category = getById(id);
        categoryRepository.delete(category);
    }
}