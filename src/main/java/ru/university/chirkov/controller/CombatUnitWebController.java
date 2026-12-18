package ru.university.chirkov.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.chirkov.dto.CombatUnitRequest;
import ru.university.chirkov.exception.BusinessException;
import ru.university.chirkov.service.CombatUnitService;

@Controller
@RequestMapping("/units")
public class CombatUnitWebController {

    private final CombatUnitService combatUnitService;

    public CombatUnitWebController(CombatUnitService combatUnitService) {
        this.combatUnitService = combatUnitService;
    }

    @PostMapping
    public String add(@RequestParam int speed,
                      @RequestParam int attackRange,
                      @RequestParam int x,
                      @RequestParam int y,
                      @RequestParam int width,
                      @RequestParam int height,
                      RedirectAttributes redirect) {
        try {
            combatUnitService.create(
                    new CombatUnitRequest(speed, attackRange, x, y, width, height)
            );
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/{id}/move")
    public String move(@PathVariable int id,
                       @RequestParam int x,
                       @RequestParam int y,
                       RedirectAttributes redirect) {
        try {
            combatUnitService.move(id, x, y);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/{id}/fire")
    public String fire(@PathVariable int id,
                       @RequestParam int direction,
                       RedirectAttributes redirect) {
        try {
            redirect.addFlashAttribute(
                    "message",
                    combatUnitService.fire(id, direction)
            );
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable int id,
                         RedirectAttributes redirect) {
        try {
            combatUnitService.delete(id);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable int id,
                         @RequestParam int speed,
                         @RequestParam int attackRange,
                         @RequestParam int damage,
                         RedirectAttributes redirect) {
        try {
            combatUnitService.updateStats(id, speed, attackRange, damage);
            redirect.addFlashAttribute(
                    "message",
                    "Характеристики юнита #" + id + " обновлены"
            );
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }
}