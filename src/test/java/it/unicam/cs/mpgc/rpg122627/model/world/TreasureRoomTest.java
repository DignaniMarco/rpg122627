package it.unicam.cs.mpgc.rpg122627.model.world;

import it.unicam.cs.mpgc.rpg122627.model.character.Hero;
import it.unicam.cs.mpgc.rpg122627.model.item.HealingPotion;
import it.unicam.cs.mpgc.rpg122627.model.item.Weapon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di {@link TreasureRoom}: raccolta, auto-equip e stanza già saccheggiata.
 */
class TreasureRoomTest {

    private Hero hero;

    @BeforeEach
    void setUp() {
        hero = new Hero("Eroe", 30, 5, 2);
        Weapon pugnale = new Weapon("Pugnale", 2);
        hero.getInventory().add(pugnale);
        hero.equipWeapon(pugnale);
    }

    @Test
    @DisplayName("Un'arma migliore viene raccolta, equipaggiata e il messaggio lo dice")
    void onEnter_betterWeapon_isEquippedAndMessageSaysSo() {
        TreasureRoom room = new TreasureRoom("Sala", "Scrigno.", new Weapon("Spada", 5));
        RoomEvent event = room.onEnter(hero);

        assertEquals(RoomEvent.Type.ITEM_FOUND, event.getType());
        assertEquals("Spada", hero.getEquippedWeapon().getName());
        assertTrue(event.getMessage().contains("equipaggiato automaticamente"));
    }

    @Test
    @DisplayName("Un'arma peggiore viene raccolta ma non equipaggiata")
    void onEnter_worseWeapon_isNotEquipped() {
        TreasureRoom room = new TreasureRoom("Sala", "Scrigno.", new Weapon("Bastone", 1));
        RoomEvent event = room.onEnter(hero);

        assertEquals("Pugnale", hero.getEquippedWeapon().getName());
        assertEquals(2, hero.getInventory().size());
        assertFalse(event.getMessage().contains("equipaggiato"));
    }

    @Test
    @DisplayName("Una pozione viene aggiunta all'inventario")
    void onEnter_potion_isAddedToInventory() {
        TreasureRoom room = new TreasureRoom("Nicchia", "Altare.", new HealingPotion("Pozione", 10));
        room.onEnter(hero);
        assertEquals(2, hero.getInventory().size());
    }

    @Test
    @DisplayName("Con l'inventario pieno il tesoro non viene preso e la stanza resta da saccheggiare")
    void onEnter_fullInventory_keepsTreasureInRoom() {
        while (!hero.getInventory().isFull()) {
            hero.getInventory().add(new HealingPotion("Riempitivo", 1));
        }
        TreasureRoom room = new TreasureRoom("Sala", "Scrigno.", new HealingPotion("Pozione", 10));
        RoomEvent event = room.onEnter(hero);

        assertEquals(RoomEvent.Type.NOTHING, event.getType());
        assertTrue(event.getMessage().contains("pieno"));
        assertEquals(hero.getInventory().getCapacity(), hero.getInventory().size());
    }

    @Test
    @DisplayName("Una seconda visita trova la stanza già saccheggiata")
    void onEnter_secondVisit_isAlreadyLooted() {
        TreasureRoom room = new TreasureRoom("Sala", "Scrigno.", new HealingPotion("Pozione", 10));
        room.onEnter(hero);
        int sizeAfterFirst = hero.getInventory().size();

        RoomEvent second = room.onEnter(hero);
        assertEquals(RoomEvent.Type.NOTHING, second.getType());
        assertTrue(second.getMessage().contains("già stata saccheggiata"));
        assertEquals(sizeAfterFirst, hero.getInventory().size());
    }
}
