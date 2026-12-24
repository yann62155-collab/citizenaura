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

    /** Effets ParticleStorm (assets/citizenaura/particle_definitions) qui composent ce style. */
    public String[] emitters() {
        return switch (this) {
            case ORBITE -> new String[]{"aura_glow", "orbite"};
            case SPIRALE -> new String[]{"spirale"};
            case HALO -> new String[]{"halo", "halo_orbit"};
            case ECLAIR -> new String[]{"aura_glow", "eclair"};
            case FOUDRE -> new String[]{"foudre", "foudre_crackle"};
            case FOUDRE_CALME -> new String[]{"foudre_calme", "calme_spark"};
        };
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static AuraStyle parse(String s) {
        for (AuraStyle st : values()) if (st.id().equalsIgnoreCase(s)) return st;
        return null;
    }
}
