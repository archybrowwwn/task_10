package ru.university.chirkov.dto;

public record CombatUnitRequest(int speed, int attackRange,
                                int x, int y, int width, int height) {
}