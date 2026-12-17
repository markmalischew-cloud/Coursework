package game;

import java.util.List; public record Menu(String kind, List<Option> options, Hero hero, Monster monster) { }
