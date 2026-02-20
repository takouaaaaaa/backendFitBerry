package com.iset.projection;

public interface CompleteUserProjection {
	Long getId();
    String getEmail();
    String getRole();
    
    // Nutritionist fields
    String getNom();
    String getPrenom();
    
    // Client fields
    Integer getAge();
    String getSexe();
    Double getPoids();
    Double getTaille();
    String getObjectifs();
    String getAllergies();
    String getMaladiesChroniques();
    String getNiveauActivite();
}
