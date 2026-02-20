package com.iset.DTO;

public class GeneratePlanRequest {
    
    private Integer age;
    private String sexe;
    private Double poids;
    private Double taille;
    private String objectifs;
    private String allergies;
    private String maladiesChroniques;
    private String niveauActivite;

    public GeneratePlanRequest() {}

    public GeneratePlanRequest(Integer age, String sexe, Double poids, Double taille, 
                              String objectifs, String allergies, String maladiesChroniques, 
                              String niveauActivite) {
        this.age = age;
        this.sexe = sexe;
        this.poids = poids;
        this.taille = taille;
        this.objectifs = objectifs;
        this.allergies = allergies;
        this.maladiesChroniques = maladiesChroniques;
        this.niveauActivite = niveauActivite;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public Double getPoids() {
        return poids;
    }

    public void setPoids(Double poids) {
        this.poids = poids;
    }

    public Double getTaille() {
        return taille;
    }

    public void setTaille(Double taille) {
        this.taille = taille;
    }

    public String getObjectifs() {
        return objectifs;
    }

    public void setObjectifs(String objectifs) {
        this.objectifs = objectifs;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getMaladiesChroniques() {
        return maladiesChroniques;
    }

    public void setMaladiesChroniques(String maladiesChroniques) {
        this.maladiesChroniques = maladiesChroniques;
    }

    public String getNiveauActivite() {
        return niveauActivite;
    }

    public void setNiveauActivite(String niveauActivite) {
        this.niveauActivite = niveauActivite;
    }
}