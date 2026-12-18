package ru.university.chirkov.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.chirkov.dto.StaticObjectRequest;
import ru.university.chirkov.exception.BusinessException;
import ru.university.chirkov.service.StaticObjectService;

@Controller
@RequestMapping("/objects")
public class StaticObjectWebController {

    private final StaticObjectService staticObjectService;

    public StaticObjectWebController(StaticObjectService staticObjectService) {
        this.staticObjectService = staticObjectService;
    }

    @PostMapping
    public String add(@RequestParam String name,
                      @RequestParam int x,
                      @RequestParam int y,
                      @RequestParam int width,
                      @RequestParam int height,
                      RedirectAttributes redirect) {
        try {
            staticObjectService.create(
                    new StaticObjectRequest(name, x, y, width, height)
            );
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/{id}/rename")
    public String rename(@PathVariable int id,
                         @RequestParam String name,
                         RedirectAttributes redirect) {
        try {
            staticObjectService.rename(id, name);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable int id,
                         RedirectAttributes redirect) {
        try {
            staticObjectService.delete(id);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }
}