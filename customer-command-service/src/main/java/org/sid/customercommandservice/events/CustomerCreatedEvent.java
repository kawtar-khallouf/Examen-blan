
package org.sid.customercommandservice.events;

public class CustomerCreatedEvent {

    private String id;
    private String nom;
    private String adresse;
    private String email;
    private String telephone;

    public CustomerCreatedEvent() {
    }

    public CustomerCreatedEvent(
            String id,
            String nom,
            String adresse,
            String email,
            String telephone
    ) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
    }

    public String id() {
        return id;
    }

    public String nom() {
        return nom;
    }

    public String adresse() {
        return adresse;
    }

    public String email() {
        return email;
    }

    public String telephone() {
        return telephone;
    }
}
