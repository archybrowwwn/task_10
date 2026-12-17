package ru.university.chirkov.service;

import org.springframework.stereotype.Service;
import ru.university.chirkov.api.BattleFieldRequest;
import ru.university.chirkov.exception.BusinessException;
import ru.university.chirkov.model.BattleField;
import ru.university.chirkov.repository.BattleFieldRepository;

import java.util.ArrayList;

@Service
public class BattleFieldService {

    private final BattleFieldRepository repository;
    private final CombatUnitService combatUnitService;
    private final StaticObjectService staticObjectService;

    public BattleFieldService(BattleFieldRepository repository,
                              CombatUnitService combatUnitService,
                              StaticObjectService staticObjectService) {
        this.repository = repository;
        this.combatUnitService = combatUnitService;
        this.staticObjectService = staticObjectService;
    }

    public BattleField create(BattleFieldRequest request) {
        checkSize(request);

        if (repository.get() != null) {
            throw new BusinessException("Поле уже существует");
        }

        BattleField battleField =
                new BattleField(request.width(), request.height(), new ArrayList<>());
        repository.save(battleField);
        return battleField;
    }

    public BattleField getOrThrow() {
        BattleField battleField = repository.get();
        if (battleField == null) {
            throw new BusinessException("Поле ещё не создано");
        }
        return battleField;
    }

    public BattleField update(BattleFieldRequest request) {
        checkSize(request);
        getOrThrow();

        for (var unit : combatUnitService.findAll()) {
            for (var cell : unit.getCells()) {
                if (cell.getX() > request.width() || cell.getY() > request.height()) {
                    throw new BusinessException("Нельзя уменьшить поле: за его пределами находится юнит");
                }
            }
        }

        for (var object : staticObjectService.findAll()) {
            for (var cell : object.getCells()) {
                if (cell.getX() > request.width() || cell.getY() > request.height()) {
                    throw new BusinessException("Нельзя уменьшить поле: за его пределами находится объект");
                }
            }
        }

        BattleField battleField =
                new BattleField(request.width(), request.height(), new ArrayList<>());
        repository.update(battleField);
        return battleField;
    }

    public void delete() {
        getOrThrow();
        combatUnitService.deleteAll();
        staticObjectService.deleteAll();
        repository.delete();
    }

    private void checkSize(BattleFieldRequest request) {
        if (request.width() <= 0 || request.height() <= 0) {
            throw new BusinessException("Ширина и высота должны быть больше нуля");
        }
    }

    public void save(BattleField battleField) {
        repository.save(battleField);
    }

    public BattleField get() {
        return repository.get();
    }

    public void update(BattleField battleField) {
        repository.update(battleField);
    }
}