package tn.esprit.autoloc.repository;

public interface ClientReservationCountProjection {
    Long getIdClient();

    String getNom();

    String getPrenom();

    Long getNombreReservations();
}
