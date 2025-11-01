package com.example.inventory.controller;
import com.example.inventory.model.Category;
import com.example.inventory.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
//@SessionAttributes({"errorMessage","id"})
public class CategoryController {
    private final CategoryRepository categoryRepo;
    public CategoryController(CategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }
    @GetMapping({"/","/category"})
    public String list(Model model) {
        model.addAttribute("categorylist", categoryRepo.findAllOrdered());
        return "category";
    }
    @GetMapping("/add-todo")
    public String showAdd(){ return "catser"; }
    @PostMapping("/add-todo")
    public String add(@RequestParam String catcode,
                      @RequestParam String catdesc,
                      RedirectAttributes ra) {
        if (categoryRepo.existsById(catcode)) {
            ra.addFlashAttribute("errorMessage", "Category code already exists.");
            return "redirect:/category";
        }
        Category c = new Category();
        c.setCatcode(catcode);
        c.setCatdesc(catdesc);
        categoryRepo.save(c);
        ra.addFlashAttribute("successMessage", "Category added.");
        return "redirect:/category";
    }
    @GetMapping("/update-todo")
    public String showEdit(@RequestParam("id") String id, Model model)
    {
        var c = categoryRepo.findById(id).orElse(null);
        if (c == null) {
            model.addAttribute("errorMessage", "Category not found.");
            return "redirect:/category";
        }
        model.addAttribute("id", c.getCatcode());
        model.addAttribute("desc", c.getCatdesc());
        return "catser";
    }
    @PostMapping("/update-todo")
    @Transactional
    public String edit(@RequestParam String oldId,
                       @RequestParam String catcode,
                       @RequestParam String catdesc,
                       RedirectAttributes ra) {
        if (!oldId.equals(catcode) && categoryRepo.existsById(catcode)) {
            ra.addFlashAttribute("errorMessage", "New category code already exists.");
            return "redirect:/category";
        }
        int n = categoryRepo.updateCategory(oldId, catcode, catdesc);
        if (n == 0) {
            ra.addFlashAttribute("errorMessage", "No record updated.");
        } else {
            ra.addFlashAttribute("successMessage", "Category updated.");
        }
        return "redirect:/category";
    }
    // add imports:
    // import org.springframework.web.servlet.mvc.support.RedirectAttributes;
    @GetMapping("/delete-todo")
    public String delete(@RequestParam("id") String id,
                         RedirectAttributes ra) {
        int children = categoryRepo.countItems(id);
        if (children > 0) {
            ra.addFlashAttribute("errorMessage", "Cannot delete: category has " + children + " item(s). Delete items first.");
            return "redirect:/category";
        }
        categoryRepo.deleteById(id);
        ra.addFlashAttribute("successMessage", "Category deleted.");
        return "redirect:/category";
    }
    @GetMapping("/see-todo")
    public String items(@RequestParam("id") String id, Model model) {
        var cat = categoryRepo.findWithItems(id).orElse(null); // loaditems via relation
        if (cat == null) {
            model.addAttribute("errorMessage","Category not found.");
            return "redirect:/category";
        }
        if (cat.getItems() == null || cat.getItems().isEmpty()) {
            model.addAttribute("errorMessage","No items for this category.");
            return "redirect:/category";
        }
        model.addAttribute("desc", cat.getCatdesc());
        model.addAttribute("itemlist", cat.getItems());
        return "items";
    }
}