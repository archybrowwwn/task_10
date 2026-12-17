package ru.university.chirkov.api;

public record CombatUnitRequest(int speed, int attackRange,
                                int x, int y, int width, int height) {
}