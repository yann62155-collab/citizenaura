package fr.citizen.aura;

import java.util.Locale;

public enum AuraStyle {
    /** Lueur autour du corps + petites particules qui tournent autour. */
    ORBITE,
    /** Deux spirales qui montent autour du joueur. */
    SPIRALE,
    /** Anneau au-dessus de la tête + petites particules qui tournent. */
    HALO,
    /** Éclairs en zigzag qui crépitent autour du corps + lueur. */
    ECLAIR,
    /** Petits éclairs très fins qui crépitent en continu autour du corps. */
    FOUDRE,
    /** Un petit éclair fin de temps en temps + une étincelle qui tourne. */
    FOUDRE_CALME;

    /** Styles dessinés à chaque tick (les autres toutes les 2 ticks). */
    public boolean everyTick() { return this == FOUDRE || this == FOUDRE_CALME; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static AuraStyle parse(String s) {
        for (AuraStyle st : values()) if (st.id().equalsIgnoreCase(s)) return st;
        return null;
    }
}
