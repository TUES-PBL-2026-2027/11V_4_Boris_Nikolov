package model;

import java.util.List;

/** Отбор от 5 до 8 играчи, първите 5 са титуляри. */
public record Team(String name, List<PlayerSeason> players) {
}
