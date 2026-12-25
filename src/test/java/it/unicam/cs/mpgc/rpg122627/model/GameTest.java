package it.unicam.cs.mpgc.rpg122627.model;

import it.unicam.cs.mpgc.rpg122627.model.behavior.AggressiveBehavior;
import it.unicam.cs.mpgc.rpg122627.model.behavior.BossBehavior;
import it.unicam.cs.mpgc.rpg122627.model.character.Enemy;
import it.unicam.cs.mpgc.rpg122627.model.character.Hero;
import it.unicam.cs.mpgc.rpg122627.model.item.HealingPotion;
import it.unicam.cs.mpgc.rpg122627.model.item.Weapon;
import it.unicam.cs.mpgc.rpg122627.model.world.BossRoom;
import it.unicam.cs.mpgc.rpg122627.model.world.CombatRoom;
import it.unicam.cs.mpgc.rpg122627.model.world.Dungeon;
import it.unicam.cs.mpgc.rpg122627.model.world.DungeonNode;
import it.unicam.cs.mpgc.rpg122627.model.world.EmptyRoom;
import it.unicam.cs.mpgc.rpg122627.persistence.GameState;
import it.unicam.cs.mpgc.rpg122627.persistence.ItemCatalog;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test della facciata {@link Game}: fuga, difesa e round-trip dello stato
 * (export/ripristino) usato dalla persistenza.
 */
class GameTest {

    private static Game gameWithSingleRoom(Hero hero, DungeonNode node) {
        return new Game(hero, new Dungeon(List.of(node), node));
    }

    @Test
    @DisplayName("Dal boss finale non si può fuggire: il combattimento continua")
    void playerFlee_inBossRoom_isRefused() {
        Enemy boss = new Enemy("Drago", 36, 9, 3, 250, new BossBehavior());
        Game game = gameWithSingleRoom(new Hero("Eroe", 35, 5, 2),
                new DungeonNode("F", new BossRoom("Antro", "Caldo.", boss)));
        game.enterCurrentRoom();

        for (int i = 0; i < 50; i++) {
            GameUpdate update = game.playerFlee();
            assertEquals(GameStatus.IN_COMBAT, game.getStatus());
            assertTrue(update.getJoinedMessage().contains("via di fuga"));
        }
        assertNotNull(game.getCurrentCombat());
    }

    @Test
    @DisplayName("In una stanza normale la fuga prima o poi riesce e si torna in esplorazione")
    void playerFlee_inCombatRoom_eventuallyEndsCombat() {
        Enemy goblin = new Enemy("Goblin", 8, 3, 1, 15, new AggressiveBehavior());
        Game game = gameWithSingleRoom(new Hero("Eroe", 35, 5, 2),
                new DungeonNode("B", new CombatRoom("Sala", "Buio.", goblin)));
        game.enterCurrentRoom();

        int attempts = 0;
        while (game.getStatus() == GameStatus.IN_COMBAT && attempts < 500) {
            game.playerFlee();
            attempts++;
        }
        assertEquals(GameStatus.EXPLORING, game.getStatus());
    }

    @Test
    @DisplayName("playerFlee fuori dal combattimento lancia IllegalStateException")
    void playerFlee_outsideCombat_throws() {
        Game game = gameWithSingleRoom(new Hero("Eroe", 35, 5, 2),
                new DungeonNode("A", new EmptyRoom("Ingresso", "Freddo.")));
        assertThrows(IllegalStateException.class, game::playerFlee);
    }

    @Test
    @DisplayName("exportState + fromState ripristinano eroe, equipaggiamento e nodo corrente")
    void exportState_fromState_roundTrip() {
        Hero hero = new Hero("Eroe", 35, 5, 2);
        Weapon spada = new Weapon("Spada d'Argento", 4);
        hero.getInventory().add(spada);
        hero.getInventory().add(new HealingPotion("Pozione Minore", 10));
        hero.equipWeapon(spada);
        hero.gainExperience(100);          // livello 2, 30 XP residui
        hero.takeDamage(12);

        DungeonNode a = new DungeonNode("A", new EmptyRoom("Ingresso", "Freddo."));
        DungeonNode b = new DungeonNode("B", new EmptyRoom("Corridoio", "Umido."));
        a.addSuccessor(b);
        Dungeon dungeon = new Dungeon(List.of(a, b), a);
        dungeon.jumpTo("B");
        GameState state = new Game(hero, dungeon).exportState();

        DungeonNode a2 = new DungeonNode("A", new EmptyRoom("Ingresso", "Freddo."));
        DungeonNode b2 = new DungeonNode("B", new EmptyRoom("Corridoio", "Umido."));
        a2.addSuccessor(b2);
        Game restored = Game.fromState(state, new Dungeon(List.of(a2, b2), a2), new ItemCatalog());

        Hero h = restored.getHero();
        assertEquals("Eroe", h.getName());
        assertEquals(hero.getLevel(), h.getLevel());
        assertEquals(hero.getExperience(), h.getExperience());
        assertEquals(hero.getMaxHp(), h.getMaxHp());
        assertEquals(hero.getCurrentHp(), h.getCurrentHp());
        assertEquals(hero.getAttackDamage(), h.getAttackDamage());
        assertEquals(hero.getDefense(), h.getDefense());
        assertEquals("Spada d'Argento", h.getEquippedWeapon().getName());
        assertEquals(2, h.getInventory().size());
        assertEquals("B", restored.getDungeon().getCurrentNode().getId());
    }

    @Test
    @DisplayName("fromState con un oggetto sconosciuto nel salvataggio lancia IllegalArgumentException")
    void fromState_unknownItem_throws() {
        GameState state = new GameState();
        state.setHeroName("Eroe");
        state.setHeroLevel(1);
        state.setHeroMaxHp(35);
        state.setHeroCurrentHp(35);
        state.setHeroBaseAttack(5);
        state.setHeroBaseDefense(2);
        state.setInventoryItemNames(List.of("Oggetto Inesistente"));
        DungeonNode a = new DungeonNode("A", new EmptyRoom("Ingresso", "Freddo."));
        Dungeon dungeon = new Dungeon(List.of(a), a);

        assertThrows(IllegalArgumentException.class,
                () -> Game.fromState(state, dungeon, new ItemCatalog()));
    }
}
