package parking.model;

import java.util.Objects;

/**
 * Classe abstraite représentant un véhicule.
 * Deux véhicules sont égaux s'ils ont la même immatriculation.
 */
public abstract class Vehicule {

    private final String immatriculation;

    protected Vehicule(String immatriculation) {
        if (immatriculation == null || immatriculation.trim().isEmpty()) {
            throw new IllegalArgumentException("Immatriculation obligatoire");
        }
        this.immatriculation = immatriculation.trim().toUpperCase();
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    /** Chaque sous-classe indique son type. */
    public abstract TypeVehicule getType();

    public double getTarifHoraire() {
        return getType().getTarifHoraire();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicule)) return false;
        return immatriculation.equals(((Vehicule) o).immatriculation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(immatriculation);
    }

    @Override
    public String toString() {
        return getType() + "[" + immatriculation + "]";
    }
}
