package com.restaurant.session07bai04.controller;

import com.restaurant.session07bai04.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Controller
@RequestMapping("/food")
public class FoodController {

    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png");
    private static final List<Food> FOODS = new CopyOnWriteArrayList<>();

    @ModelAttribute("categories")
    public List<String> categories() {
        return Arrays.asList("Khai vi", "Mon chinh", "Do uong", "Trang mieng");
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        if (!model.containsAttribute("food")) {
            model.addAttribute("food", new Food());
        }
        model.addAttribute("foods", FOODS);
        return "add-food";
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam(value = "id", required = false) String id, Model model, RedirectAttributes redirectAttributes) {
        if (id == null || id.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Thieu ma mon an can xem chi tiet.");
            return "redirect:/food/add";
        }

        Food food = findFoodById(id);
        if (food == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay mon an can xem chi tiet.");
            return "redirect:/food/add";
        }

        model.addAttribute("food", food);
        return "food-detail";
    }

    @PostMapping("/add")
    public String addFood(
            @ModelAttribute("food") Food food,
            @RequestParam("image") MultipartFile file,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (!validateFood(food, file, model)) {
            model.addAttribute("foods", FOODS);
            return "add-food";
        }

        food.setId(UUID.randomUUID().toString());

        String savedFileName;
        try {
            savedFileName = saveImage(file);
        } catch (IOException ex) {
            model.addAttribute("imageError", "Khong the luu file anh. Vui long thu lai.");
            model.addAttribute("foods", FOODS);
            return "add-food";
        }

        food.setImageFileName(savedFileName);
        food.setImagePath(UPLOAD_DIR + savedFileName);
        FOODS.add(food);

        System.out.println("Da them mon: " + food.getName() + " | Danh muc: " + food.getCategory()
                + " | Gia: " + food.getPrice() + " | Anh: " + food.getImagePath());
        System.out.println("Tong so mon hien tai: " + FOODS.size());

        redirectAttributes.addFlashAttribute("successMessage", "Them mon an thanh cong!");
        return "redirect:/food/detail?id=" + food.getId();
    }

    private boolean validateFood(Food food, MultipartFile file, Model model) {
        boolean hasValidationError = false;

        if (food.getName() == null || food.getName().trim().isEmpty()) {
            model.addAttribute("nameError", "Ten mon an khong duoc de trong");
            hasValidationError = true;
        }
        if (food.getCategory() == null || food.getCategory().trim().isEmpty()) {
            model.addAttribute("categoryError", "Danh muc khong duoc de trong");
            hasValidationError = true;
        }
        if (food.getPrice() == null) {
            model.addAttribute("priceError", "Gia tien khong duoc de trong");
            hasValidationError = true;
        } else if (food.getPrice() < 0) {
            model.addAttribute("priceError", "Gia tien phai >= 0");
            hasValidationError = true;
        }

        if (!validateImage(file, model)) {
            hasValidationError = true;
        }

        return !hasValidationError;
    }

    private boolean validateImage(MultipartFile file, Model model) {
        if (file == null || file.isEmpty()) {
            model.addAttribute("imageError", "Ban phai dinh kem anh mon an");
            return false;
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !hasAllowedExtension(originalName)) {
            model.addAttribute("imageError", "Chi chap nhan file .jpg, .jpeg, .png");
            return false;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            model.addAttribute("imageError", "File upload phai la dinh dang image/*");
            return false;
        }

        return true;
    }

    private String saveImage(MultipartFile file) throws IOException {
        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
            throw new IOException("Cannot create upload directory");
        }

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName == null ? "" : originalName);
        if (extension.isEmpty()) {
            throw new IOException("Invalid file extension");
        }
        String savedName = UUID.randomUUID() + "." + extension;
        File savedFile = new File(uploadFolder, savedName);
        file.transferTo(savedFile);
        return savedName;
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSizeExceeded(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("imageError", "File anh vuot qua gioi han 2MB.");
        return "redirect:/food/add";
    }

    private Food findFoodById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return FOODS.stream()
                .filter(food -> id.equals(food.getId()))
                .findFirst()
                .orElse(null);
    }

    private boolean hasAllowedExtension(String fileName) {
        String extension = getExtension(fileName);
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    private String getExtension(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(index + 1).toLowerCase();
    }
}


