package ru.university.chirkov.service;

import org.springframework.stereotype.Service;
import ru.university.chirkov.dto.StaticObjectRequest;
import ru.university.chirkov.exception.BusinessException;
import ru.university.chirkov.exception.StaticObjectNameException;
import ru.university.chirkov.exception.StaticObjectNotFoundException;
import ru.university.chirkov.model.BattleField;
import ru.university.chirkov.model.Cell;
import ru.university.chirkov.model.CombatUnit;
import ru.university.chirkov.model.StaticObject;
import ru.university.chirkov.repository.BattleFieldRepository;
import ru.university.chirkov.repository.CombatUnitRepository;
import ru.university.chirkov.repository.StaticObjectRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class StaticObjectService {

    private final StaticObjectRepository repository;
    private final BattleFieldRepository battleFieldRepository;
    private final CombatUnitRepository combatUnitRepository;

    public StaticObjectService(StaticObjectRepository repository,
                               BattleFieldRepository battleFieldRepository,
                               CombatUnitRepository combatUnitRepository) {
        this.repository = repository;
        this.battleFieldRepository = battleFieldRepository;
        this.combatUnitRepository = combatUnitRepository;
    }

    public StaticObject create(StaticObjectRequest request) {
        BattleField battleField = battleFieldRepository.get();

        if (battleField == null) {
            throw new BusinessException("Сначала создайте поле");
        }

        String name = validateName(request.name());
        validateSize(request.width(), request.height());
        validatePosition(request, battleField);

        List<Cell> cells = createCells(
                request.x(),
                request.y(),
                request.width(),
                request.height()
        );

        validateCells(cells);

        StaticObject object = new StaticObject(name, cells);
        repository.add(object);

        return object;
    }

    public StaticObject rename(int id, String newName) {
        String name = validateName(newName);
        StaticObject object = findByIdOrThrow(id);

        object.setName(name);
        repository.update(object);

        return object;
    }

    public void delete(int id) {
        if (!repository.remove(id)) {
            throw new StaticObjectNotFoundException(id);
        }
    }

    public List<StaticObject> findAll() {
        return repository.findAll();
    }

    public StaticObject findById(int id) {
        return repository.findById(id);
    }

    public void add(StaticObject object) {
        repository.add(object);
    }

    public boolean update(StaticObject object) {
        return repository.update(object);
    }

    public boolean remove(int id) {
        return repository.remove(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    private String validateName(String name) {
        String trimmedName = name == null ? "" : name.trim();

        if (trimmedName.isEmpty()) {
            throw new StaticObjectNameException();
        }

        return trimmedName;
    }

    private void validateSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new BusinessException("Размеры должны быть больше нуля");
        }
    }

    private void validatePosition(StaticObjectRequest request,
                                  BattleField battleField) {
        if (request.x() < 1 || request.y() < 1
                || request.x() + request.width() - 1 > battleField.getWidth()
                || request.y() + request.height() - 1 > battleField.getHeight()) {
            throw new BusinessException("Объект выходит за границы поля");
        }
    }

    private List<Cell> createCells(int x, int y, int width, int height) {
        List<Cell> cells = new ArrayList<>();

        for (int row = y; row < y + height; row++) {
            for (int col = x; col < x + width; col++) {
                cells.add(new Cell(col, row));
            }
        }

        return cells;
    }

    private void validateCells(List<Cell> cells) {
        for (StaticObject object : repository.findAll()) {
            if (overlaps(cells, object.getCells())) {
                throw new BusinessException(
                        "Клетка занята статическим объектом"
                );
            }
        }

        for (CombatUnit unit : combatUnitRepository.findAll()) {
            if (overlaps(cells, unit.getCells())) {
                throw new BusinessException(
                        "Клетка занята боевой единицей"
                );
            }
        }
    }

    private StaticObject findByIdOrThrow(int id) {
        StaticObject object = repository.findById(id);

        if (object == null) {
            throw new StaticObjectNotFoundException(id);
        }

        return object;
    }

    private boolean overlaps(List<Cell> first, List<Cell> second) {
        for (Cell firstCell : first) {
            for (Cell secondCell : second) {
                if (firstCell.getX() == secondCell.getX()
                        && firstCell.getY() == secondCell.getY()) {
                    return true;
                }
            }
        }

        return false;
    }
}