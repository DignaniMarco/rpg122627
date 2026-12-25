package it.unicam.cs.mpgc.rpg122627.model.combat;

import it.unicam.cs.mpgc.rpg122627.model.behavior.AggressiveBehavior;
import it.unicam.cs.mpgc.rpg122627.model.character.Enemy;
import it.unicam.cs.mpgc.rpg122627.model.character.Hero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test dell'effetto di {@link DefendAction} dentro {@link Combat}:
 * la difesa dell'eroe raddoppia per il solo prossimo colpo nemico.
 */
class DefendActionTest {

    private Hero hero;
    private Enemy enemy;
    private Combat combat;

    @BeforeEach
    void setUp() {
        hero = new Hero("Eroe", 30, 5, 2);                                   // DEF 2
        enemy = new Enemy("Orco", 50, 9, 1, 10, new AggressiveBehavior());   // ATK 9
        combat = new Combat(hero, enemy);
    }

    @Test
    @DisplayName("Senza difesa il colpo nemico fa ATK - DEF danni")
    void enemyTurn_withoutDefend_dealsFullDamage() {
        combat.heroTurn(new AttackAction());
        combat.enemyTurn();
        assertEquals(30 - (9 - 2), hero.getCurrentHp());
    }

    @Test
    @DisplayName("Dopo Difenditi la DEF raddoppia: il colpo nemico fa ATK - 2*DEF danni")
    void enemyTurn_afterDefend_dealsReducedDamage() {
        combat.heroTurn(new DefendAction());
        combat.enemyTurn();
        assertEquals(30 - (9 - 4), hero.getCurrentHp());
    }

    @Test
    @DisplayName("La difesa vale per un solo colpo: il turno successivo torna normale")
    void defend_lastsOneEnemyTurnOnly() {
        combat.heroTurn(new DefendAction());
        combat.enemyTurn();                       // 30 - 5 = 25
        combat.heroTurn(new AttackAction());
        combat.enemyTurn();                       // 25 - 7 = 18
        assertEquals(18, hero.getCurrentHp());
    }

    @Test
    @DisplayName("DefendAction si dichiara difensiva, le altre azioni no")
    void isDefensive_onlyForDefendAction() {
        assertTrue(new DefendAction().isDefensive());
        assertFalse(new AttackAction().isDefensive());
        assertFalse(new FleeAction().isDefensive());
    }
}
