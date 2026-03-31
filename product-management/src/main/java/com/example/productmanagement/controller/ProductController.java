package com.example.productmanagement.controller;

import com.example.productmanagement.model.Category;
import com.example.productmanagement.model.Product;
import com.example.productmanagement.service.CategoryService;
import com.example.productmanagement.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Controller for managing product CRUD operations.
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    private static final String UPLOAD_DIR = "uploads/product-images";
    private static final int PAGE_SIZE = 5;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    /**
     * Display list of all products with search, pagination, sort, and filter.
     */
    @GetMapping
    public String listProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {

        boolean ascending = "asc".equalsIgnoreCase(sortDir);
        Page<Product> productPage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            if (categoryId != null && categoryId > 0) {
                productPage = productService.searchByNameAndCategory(keyword.trim(), categoryId, page, PAGE_SIZE, sortBy, ascending);
            } else {
                productPage = productService.searchByName(keyword.trim(), page, PAGE_SIZE, sortBy, ascending);
            }
        } else if (categoryId != null && categoryId > 0) {
            productPage = productService.findByCategory(categoryId, page, PAGE_SIZE, sortBy, ascending);
        } else {
            productPage = productService.findAll(page, PAGE_SIZE, sortBy, ascending);
        }

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", ascending ? "desc" : "asc");
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("categoryId", categoryId != null ? categoryId : "");

        return "product/products";
    }

    /**
     * Show create product form.
     */
    @GetMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        return "product/create";
    }

    /**
     * Process create product form submission.
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createProduct(@ModelAttribute("product") Product product,
                                 Model model,
                                 Long categoryId,
                                 @RequestParam("imageFile") MultipartFile imageFile,
                                 RedirectAttributes redirectAttributes) {
        boolean hasError = false;
        
        // Validate name
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            model.addAttribute("nameError", "Product name is required");
            hasError = true;
        } else if (product.getName().trim().length() < 3) {
            model.addAttribute("nameError", "Product name must be at least 3 characters");
            hasError = true;
        }
        
        // Validate price
        if (product.getPrice() == null) {
            model.addAttribute("priceError", "Price is required");
            hasError = true;
        } else if (product.getPrice() < 1) {
            model.addAttribute("priceError", "Price must be greater than or equal to $1");
            hasError = true;
        }
        
        // Validate image
        if (imageFile.isEmpty()) {
            model.addAttribute("imageError", "Please select an image to upload");
            hasError = true;
        } else {
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                model.addAttribute("imageError", "Please upload a valid image file (JPG, PNG, GIF, WEBP)");
                hasError = true;
            }
        }
        
        // Validate category
        if (categoryId == null || categoryId <= 0) {
            model.addAttribute("categoryError", "Please select a category");
            hasError = true;
        }
        
        if (hasError) {
            return "product/create";
        }
        
        // Set category
        categoryService.findById(categoryId).ifPresent(product::setCategory);
        
        // Process uploaded image
        try {
            String fileName = saveImage(imageFile);
            product.setImage("/uploads/product-images/" + fileName);
        } catch (IOException e) {
            model.addAttribute("imageError", "Failed to upload image: " + e.getMessage());
            return "product/create";
        }
        
        productService.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Product created successfully!");
        return "redirect:/products";
    }

    /**
     * Show edit product form.
     */
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        return productService.findById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    model.addAttribute("categories", categoryService.findAll());
                    return "product/edit";
                })
                .orElse("redirect:/products");
    }

    /**
     * Process edit product form submission.
     */
    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateProduct(@PathVariable Long id,
                                 @ModelAttribute("product") Product product,
                                 Model model,
                                 Long categoryId,
                                 @RequestParam("imageFile") MultipartFile imageFile,
                                 RedirectAttributes redirectAttributes) {
        boolean hasError = false;
        
        // Validate name
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            model.addAttribute("nameError", "Product name is required");
            hasError = true;
        } else if (product.getName().trim().length() < 3) {
            model.addAttribute("nameError", "Product name must be at least 3 characters");
            hasError = true;
        }
        
        // Validate price
        if (product.getPrice() == null) {
            model.addAttribute("priceError", "Price is required");
            hasError = true;
        } else if (product.getPrice() < 1) {
            model.addAttribute("priceError", "Price must be greater than or equal to $1");
            hasError = true;
        }
        
        // Validate image (only if new file uploaded)
        if (!imageFile.isEmpty()) {
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                model.addAttribute("imageError", "Please upload a valid image file (JPG, PNG, GIF, WEBP)");
                hasError = true;
            }
        }
        
        // Validate category
        if (categoryId == null || categoryId <= 0) {
            model.addAttribute("categoryError", "Please select a category");
            hasError = true;
        }
        
        if (hasError) {
            return "product/edit";
        }
        
        // Set category
        categoryService.findById(categoryId).ifPresent(product::setCategory);
        
        // Process uploaded image (if new image is uploaded)
        if (!imageFile.isEmpty()) {
            try {
                String fileName = saveImage(imageFile);
                product.setImage("/uploads/product-images/" + fileName);
            } catch (IOException e) {
                model.addAttribute("imageError", "Failed to upload image: " + e.getMessage());
                return "product/edit";
            }
        } else {
            // Keep existing image if no new upload
            productService.findById(id).ifPresent(existingProduct -> {
                product.setImage(existingProduct.getImage());
            });
        }
        
        product.setId(id);
        productService.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully!");
        return "redirect:/products";
    }

    /**
     * Delete a product.
     */
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully!");
        return "redirect:/products";
    }
    
    /**
     * Populate categories for all requests.
     */
    @ModelAttribute("categories")
    public List<Category> populateCategories() {
        return categoryService.findAll();
    }
    
    /**
     * Save uploaded image file.
     */
    private String saveImage(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        String originalFileName = file.getOriginalFilename();
        String extension = originalFileName != null && originalFileName.contains(".") 
                ? originalFileName.substring(originalFileName.lastIndexOf(".")) 
                : "";
        String fileName = UUID.randomUUID().toString() + extension;
        
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        
        return fileName;
    }
}
