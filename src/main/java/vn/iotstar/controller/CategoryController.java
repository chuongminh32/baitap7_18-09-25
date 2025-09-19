package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.entity.Category;
import vn.iotstar.service.CategoryService;

import java.io.File;
import java.io.IOException;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService service;

    // Thư mục lưu file ảnh ngoài project (tự động tạo nếu chưa có)
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    // 👉 Danh sách + tìm kiếm + phân trang
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "") String keyword,
                       Model model) {
        Page<Category> categories = service.search(keyword, PageRequest.of(page, 5));
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        return "category/list";
    }

    // 👉 Form thêm
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("category", new Category());
        return "category/form";
    }

    // 👉 Lưu (thêm/sửa)
    @PostMapping("/save")
    public String save(@ModelAttribute Category category,
                       @RequestParam("file") MultipartFile file) throws IOException {

        if (!file.isEmpty()) {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // tạo tên file mới để tránh trùng
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File dest = new File(UPLOAD_DIR + fileName);
            file.transferTo(dest);

            // gán đường dẫn web để Thymeleaf load được
            category.setImages("/uploads/" + fileName);
        }

        service.save(category);
        return "redirect:/categories";
    }

    // 👉 Form sửa
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        model.addAttribute("category", service.findById(id).orElseThrow());
        return "category/form";
    }

    // 👉 Xóa
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        service.deleteById(id);
        return "redirect:/categories";
    }
}
