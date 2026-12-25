package it.unicam.cs.mpgc.rpg122627.model.world;

import it.unicam.cs.mpgc.rpg122627.model.character.Hero;
import it.unicam.cs.mpgc.rpg122627.model.item.Weapon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di {@link NpcRoom}. Le probabilità 0.0 e 1.0 rendono il test
 * deterministico senza bisogno di un seed ({@code nextDouble()} è in [0, 1)).
 */
class NpcRoomTest {

    private Hero hero;

    @BeforeEach
    void setUp() {
        hero = new Hero("Eroe", 30, 5, 2);
    }

    @Test
    @DisplayName("Con probabilità 1.0 l'NPC dona l'oggetto, che viene equipaggiato se migliore")
    void onEnter_alwaysDrops_givesAndEquipsItem() {
        NpcRoom room = new NpcRoom("Antro", "Braciere.", "Negoziante",
                new Weapon("Spada", 4), 1.0, new java.util.Random(1));
        RoomEvent event = room.onEnter(hero);

        assertEquals(RoomEvent.Type.ITEM_FOUND, event.getType());
        assertEquals("Spada", hero.getEquippedWeapon().getName());
        assertTrue(event.getMessage().contains("equipaggiato automaticamente"));
    }

    @Test
    @DisplayName("Con probabilità 0.0 l'NPC non dona nulla")
    void onEnter_neverDrops_givesNothing() {
        NpcRoom room = new NpcRoom("Antro", "Braciere.", "Negoziante",
                new Weapon("Spada", 4), 0.0, new java.util.Random(1));
        RoomEvent event = room.onEnter(hero);

        assertEquals(RoomEvent.Type.NOTHING, event.getType());
        assertTrue(hero.getInventory().isEmpty());
    }

    @Test
    @DisplayName("Una seconda visita non ripete il dono")
    void onEnter_secondVisit_doesNotDropAgain() {
        NpcRoom room = new NpcRoom("Antro", "Braciere.", "Negoziante",
                new Weapon("Spada", 4), 1.0, new java.util.Random(1));
        room.onEnter(hero);
        RoomEvent second = room.onEnter(hero);

        assertEquals(RoomEvent.Type.NOTHING, second.getType());
        assertEquals(1, hero.getInventory().size());
    }

    @Test
    @DisplayName("Una probabilità fuori da [0, 1] viene rifiutata")
    void constructor_invalidProbability_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new NpcRoom("A", "d", "N", new Weapon("S", 1), 1.5));
    }
}
