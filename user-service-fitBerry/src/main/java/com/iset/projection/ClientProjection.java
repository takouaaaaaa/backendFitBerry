package com.iset.projection;

public interface ClientProjection extends UserProjection {
    Integer getAge();
    String getSexe();
    Double getPoids();
    Double getTaille();
    String getObjectifs();
    String getAllergies();
    String getMaladiesChroniques();
    String getNiveauActivite();
}
