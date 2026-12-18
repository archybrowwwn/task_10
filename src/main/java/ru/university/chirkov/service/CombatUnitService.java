package ru.university.chirkov.service;

import org.springframework.stereotype.Service;
import ru.university.chirkov.dto.CombatUnitRequest;
import ru.university.chirkov.exception.BusinessException;
import ru.university.chirkov.exception.CombatUnitNotFoundException;
import ru.university.chirkov.model.BattleField;
import ru.university.chirkov.model.Cell;
import ru.university.chirkov.model.CombatUnit;
import ru.university.chirkov.model.StaticObject;
import ru.university.chirkov.repository.BattleFieldRepository;
import ru.university.chirkov.repository.CombatUnitRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class CombatUnitService {

    private final CombatUnitRepository repository;
    private final BattleFieldRepository battleFieldRepository;
    private final StaticObjectService staticObjectService;

    public CombatUnitService(CombatUnitRepository repository,
                             BattleFieldRepository battleFieldRepository,
                             StaticObjectService staticObjectService) {
        this.repository = repository;
        this.battleFieldRepository = battleFieldRepository;
        this.staticObjectService = staticObjectService;
    }

    public CombatUnit create(CombatUnitRequest request) {
        BattleField battleField = battleFieldRepository.get();

        if (battleField == null) {
            throw new BusinessException("Сначала создайте поле");
        }

        validateStats(request.speed(), request.attackRange());
        validateSize(request.width(), request.height());
        validatePosition(
                request.x(),
                request.y(),
                request.width(),
                request.height(),
                battleField
        );

        List<Cell> cells = createCells(
                request.x(),
                request.y(),
                request.width(),
                request.height()
        );

        validateCells(cells);

        CombatUnit unit = new CombatUnit(cells, request.speed());
        unit.setAttackRange(request.attackRange());

        repository.add(unit);
        return unit;
    }

    public CombatUnit updateStats(int id, int speed, int attackRange, int damage) {
        CombatUnit unit = findByIdOrThrow(id);

        validateStats(speed, attackRange);

        if (damage <= 0) {
            throw new BusinessException("Урон должен быть больше нуля");
        }

        unit.setSpeed(speed);
        unit.setAttackRange(attackRange);
        unit.setDamage(damage);

        repository.update(unit);
        return unit;
    }

    public CombatUnit move(int id, int x, int y) {
        BattleField battleField = battleFieldRepository.get();

        if (battleField == null) {
            throw new BusinessException("Сначала создайте поле");
        }

        CombatUnit unit = findByIdOrThrow(id);

        if (unit.isDestroyed()) {
            throw new BusinessException("Уничтоженный юнит не может двигаться");
        }

        if (unit.getSpeed() == 0) {
            throw new BusinessException("Этот юнит неподвижен");
        }

        int currentX = unit.getCells().get(0).getX();
        int currentY = unit.getCells().get(0).getY();

        for (Cell cell : unit.getCells()) {
            currentX = Math.min(currentX, cell.getX());
            currentY = Math.min(currentY, cell.getY());
        }

        int width = 0;
        int height = 0;

        for (Cell cell : unit.getCells()) {
            width = Math.max(width, cell.getX() - currentX + 1);
            height = Math.max(height, cell.getY() - currentY + 1);
        }

        if (x < 1 || y < 1
                || x + width - 1 > battleField.getWidth()
                || y + height - 1 > battleField.getHeight()) {
            throw new BusinessException("Координаты за пределами поля");
        }

        if (x != currentX && y != currentY) {
            throw new BusinessException(
                    "Двигаться можно только по горизонтали или вертикали"
            );
        }

        int dx = x - currentX;
        int dy = y - currentY;
        int distance = Math.abs(dx) + Math.abs(dy);

        if (distance == 0 || distance > unit.getSpeed()) {
            throw new BusinessException("Недопустимое расстояние");
        }

        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        int stepX = Integer.compare(dx, 0);
        int stepY = Integer.compare(dy, 0);

        List<CombatUnit> allUnits = repository.findAll();
        List<StaticObject> allObjects = staticObjectService.findAll();

        for (int step = 1; step <= steps; step++) {
            for (Cell oldCell : unit.getCells()) {
                int nextX = oldCell.getX() + stepX * step;
                int nextY = oldCell.getY() + stepY * step;

                for (CombatUnit other : allUnits) {
                    if (other.getId() != id
                            && occupies(other.getCells(), nextX, nextY)) {
                        throw new BusinessException("Путь занят другим юнитом");
                    }
                }

                for (StaticObject object : allObjects) {
                    if (occupies(object.getCells(), nextX, nextY)) {
                        throw new BusinessException("Путь заблокирован объектом");
                    }
                }
            }
        }

        List<Cell> newCells = new ArrayList<>();

        for (Cell cell : unit.getCells()) {
            newCells.add(new Cell(
                    cell.getX() + dx,
                    cell.getY() + dy
            ));
        }

        unit.setCells(newCells);
        repository.update(unit);

        return unit;
    }

    public String fire(int shooterId, int direction) {
        BattleField battleField = battleFieldRepository.get();

        if (battleField == null) {
            throw new BusinessException("Сначала создайте поле");
        }

        CombatUnit shooter = findByIdOrThrow(shooterId);

        if (shooter.isDestroyed()) {
            throw new BusinessException("Уничтоженный юнит не может стрелять");
        }

        int dx = 0;
        int dy = 0;

        if (direction == 1) {
            dy = -1;
        } else if (direction == 2) {
            dy = 1;
        } else if (direction == 3) {
            dx = -1;
        } else if (direction == 4) {
            dx = 1;
        } else {
            throw new BusinessException("Неизвестное направление");
        }

        int startX = shooter.getCells().get(0).getX();
        int startY = shooter.getCells().get(0).getY();

        for (Cell cell : shooter.getCells()) {
            if (direction == 1) {
                startY = Math.min(startY, cell.getY());
            } else if (direction == 2) {
                startY = Math.max(startY, cell.getY());
            } else if (direction == 3) {
                startX = Math.min(startX, cell.getX());
            } else {
                startX = Math.max(startX, cell.getX());
            }
        }

        List<CombatUnit> allUnits = repository.findAll();
        List<StaticObject> allObjects = staticObjectService.findAll();

        for (int distance = 1; distance <= shooter.getAttackRange(); distance++) {
            int x = startX + dx * distance;
            int y = startY + dy * distance;

            if (x < 1 || x > battleField.getWidth()
                    || y < 1 || y > battleField.getHeight()) {
                return "Снаряд покинул пределы поля";
            }

            for (StaticObject object : allObjects) {
                if (occupies(object.getCells(), x, y)) {
                    return "Снаряд попал в препятствие: " + object.getName()
                            + " в клетке (" + x + ", " + y + ")";
                }
            }

            for (CombatUnit target : allUnits) {
                if (target.getId() == shooterId || target.isDestroyed()) {
                    continue;
                }

                if (occupies(target.getCells(), x, y)) {
                    int oldHealth = target.getHealth();
                    target.setHealth(oldHealth - shooter.getDamage());

                    String result = "Попадание в юнита #" + target.getId()
                            + ". Здоровье: " + oldHealth + " -> " + target.getHealth();

                    if (target.isDestroyed()) {
                        repository.remove(target.getId());
                        result += ". Юнит #" + target.getId() + " уничтожен";
                    } else {
                        repository.update(target);
                    }

                    return result;
                }
            }
        }

        return "Выстрел не достиг цели";
    }

    public void delete(int id) {
        if (!repository.remove(id)) {
            throw new CombatUnitNotFoundException(id);
        }
    }

    public void add(CombatUnit unit) {
        repository.add(unit);
    }

    public List<CombatUnit> findAll() {
        return repository.findAll();
    }

    public CombatUnit findById(int id) {
        return repository.findById(id);
    }

    public boolean update(CombatUnit unit) {
        return repository.update(unit);
    }

    public boolean remove(int id) {
        return repository.remove(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    private void validateStats(int speed, int attackRange) {
        if (speed < 0) {
            throw new BusinessException("Скорость не может быть отрицательной");
        }

        if (attackRange <= 0) {
            throw new BusinessException(
                    "Дальность стрельбы должна быть больше нуля"
            );
        }
    }

    private void validateSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new BusinessException("Размеры должны быть больше нуля");
        }
    }

    private void validatePosition(int x, int y, int width, int height,
                                  BattleField battleField) {
        if (x < 1 || y < 1
                || x + width - 1 > battleField.getWidth()
                || y + height - 1 > battleField.getHeight()) {
            throw new BusinessException("Юнит выходит за пределы поля");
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
        for (CombatUnit unit : repository.findAll()) {
            if (overlaps(cells, unit.getCells())) {
                throw new BusinessException(
                        "Клетка занята другой боевой единицей"
                );
            }
        }

        for (StaticObject object : staticObjectService.findAll()) {
            if (overlaps(cells, object.getCells())) {
                throw new BusinessException(
                        "Клетка занята статическим объектом"
                );
            }
        }
    }

    private CombatUnit findByIdOrThrow(int id) {
        CombatUnit unit = repository.findById(id);

        if (unit == null) {
            throw new CombatUnitNotFoundException(id);
        }

        return unit;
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

    private boolean occupies(List<Cell> cells, int x, int y) {
        for (Cell cell : cells) {
            if (cell.getX() == x && cell.getY() == y) {
                return true;
            }
        }

        return false;
    }
}