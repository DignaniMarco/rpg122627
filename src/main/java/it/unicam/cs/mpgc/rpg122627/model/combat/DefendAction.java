package it.unicam.cs.mpgc.rpg122627.model.combat;

import it.unicam.cs.mpgc.rpg122627.model.character.Character;

/**
 * Azione difensiva: l'attore salta il proprio attacco per prepararsi
 * a parare quello avversario.
 * <p>
 *  L'effetto è applicato da {@link Combat}: l'azione si dichiara difensiva
 *  ({@link #isDefensive()}) e la difesa dell'eroe raddoppia per il prossimo
 *  turno del nemico.
 */
public class DefendAction implements Action {

    @Override
    public ActionResult execute(Character actor, Character target) {
        String message = "%s si mette in difesa.".formatted(actor.getName());
        return ActionResult.of(message, 0);
    }

    @Override
    public String getName() {
        return "Difenditi";
    }

    @Override
    public boolean isDefensive() {
        return true;
    }
}