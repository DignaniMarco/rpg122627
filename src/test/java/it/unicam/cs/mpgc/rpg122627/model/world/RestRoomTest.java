package it.unicam.cs.mpgc.rpg122627.model.world;

import it.unicam.cs.mpgc.rpg122627.model.character.Hero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di {@link RestRoom}: cura fino a una soglia percentuale, una sola volta.
 */
class RestRoomTest {

    private Hero hero;

    @BeforeEach
    void setUp() {
        hero = new Hero("Eroe", 20, 5, 2);
    }

    @Test
    @DisplayName("Sotto la soglia l'eroe viene curato fino alla soglia (50% di 20 = 10 HP)")
    void onEnter_belowThreshold_healsUpToThreshold() {
        hero.takeDamage(15);                       // HP 5
        RestRoom room = new RestRoom("Fontana", "Acqua.", 0.5);
        RoomEvent event = room.onEnter(hero);

        assertEquals(10, hero.getCurrentHp());
        assertTrue(event.getMessage().contains("recupera"));
    }

    @Test
    @DisplayName("Sopra la soglia la stanza non cura e non toglie HP")
    void onEnter_aboveThreshold_changesNothing() {
        hero.takeDamage(2);                        // HP 18
        RestRoom room = new RestRoom("Fontana", "Acqua.", 0.5);
        RoomEvent event = room.onEnter(hero);

        assertEquals(18, hero.getCurrentHp());
        assertTrue(event.getMessage().contains("già in forze"));
    }

    @Test
    @DisplayName("La stanza si attiva una sola volta")
    void onEnter_secondVisit_hasNoEffect() {
        hero.takeDamage(15);
        RestRoom room = new RestRoom("Fontana", "Acqua.", 0.5);
        room.onEnter(hero);
        hero.takeDamage(5);                        // HP 5 di nuovo

        RoomEvent second = room.onEnter(hero);
        assertEquals(5, hero.getCurrentHp());
        assertTrue(second.getMessage().contains("già stata usata"));
    }

    @Test
    @DisplayName("Una soglia fuori da (0, 1] viene rifiutata")
    void constructor_invalidThreshold_throws() {
        assertThrows(IllegalArgumentException.class, () -> new RestRoom("R", "d", 0.0));
        assertThrows(IllegalArgumentException.class, () -> new RestRoom("R", "d", 1.5));
    }
}
