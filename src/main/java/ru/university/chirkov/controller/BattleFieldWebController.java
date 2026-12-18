package ru.university.chirkov.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.chirkov.dto.BattleFieldRequest;
import ru.university.chirkov.exception.BusinessException;
import ru.university.chirkov.model.BattleField;
import ru.university.chirkov.service.BattleFieldService;
import ru.university.chirkov.service.CombatUnitService;
import ru.university.chirkov.service.StaticObjectService;
import ru.university.chirkov.ui.CellView;

import java.util.ArrayList;
import java.util.List;

@Controller
public class BattleFieldWebController {

    private final BattleFieldService battleFieldService;
    private final CombatUnitService combatUnitService;
    private final StaticObjectService staticObjectService;

    public BattleFieldWebController(BattleFieldService battleFieldService,
                                    CombatUnitService combatUnitService,
                                    StaticObjectService staticObjectService) {
        this.battleFieldService = battleFieldService;
        this.combatUnitService = combatUnitService;
        this.staticObjectService = staticObjectService;
    }

    @GetMapping("/")
    public String home(Model model) {
        BattleField field = battleFieldService.get();
        model.addAttribute("field", field);

        if (field != null) {
            model.addAttribute("rows", buildGrid(field));
            model.addAttribute("units", combatUnitService.findAll());
            model.addAttribute("objects", staticObjectService.findAll());
        }

        return "index";
    }

    @PostMapping("/field")
    public String createField(@RequestParam int width,
                              @RequestParam int height,
                              RedirectAttributes redirect) {
        try {
            battleFieldService.create(new BattleFieldRequest(width, height));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/field/update")
    public String updateField(@RequestParam int width,
                              @RequestParam int height,
                              RedirectAttributes redirect) {
        try {
            battleFieldService.update(new BattleFieldRequest(width, height));
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/field/delete")
    public String deleteField(RedirectAttributes redirect) {
        try {
            battleFieldService.delete();
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }

    private List<List<CellView>> buildGrid(BattleField field) {
        CellView[][] grid = new CellView[field.getHeight()][field.getWidth()];

        for (var object : staticObjectService.findAll()) {
            String name = object.getName();
            String letter = name == null || name.isBlank()
                    ? "#"
                    : name.substring(0, 1).toUpperCase();

            for (var cell : object.getCells()) {
                if (inside(field, cell.getX(), cell.getY())) {
                    grid[cell.getY() - 1][cell.getX() - 1] = new CellView(
                            letter,
                            "object",
                            name + " (" + cell.getX() + ", " + cell.getY() + ")"
                    );
                }
            }
        }

        for (var unit : combatUnitService.findAll()) {
            for (var cell : unit.getCells()) {
                if (inside(field, cell.getX(), cell.getY())) {
                    grid[cell.getY() - 1][cell.getX() - 1] = new CellView(
                            String.valueOf(unit.getId()),
                            "unit",
                            "Юнит #" + unit.getId() + ", здоровье "
                                    + unit.getHealth()
                                    + " (" + cell.getX() + ", " + cell.getY() + ")"
                    );
                }
            }
        }

        List<List<CellView>> rows = new ArrayList<>();

        for (int y = 0; y < field.getHeight(); y++) {
            List<CellView> row = new ArrayList<>();

            for (int x = 0; x < field.getWidth(); x++) {
                if (grid[y][x] != null) {
                    row.add(grid[y][x]);
                } else {
                    row.add(new CellView(
                            "",
                            "empty",
                            "(" + (x + 1) + ", " + (y + 1) + ")"
                    ));
                }
            }

            rows.add(row);
        }

        return rows;
    }

    private boolean inside(BattleField field, int x, int y) {
        return x >= 1 && y >= 1
                && x <= field.getWidth()
                && y <= field.getHeight();
    }
}