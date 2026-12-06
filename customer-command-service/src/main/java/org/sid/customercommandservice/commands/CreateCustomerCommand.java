
package org.sid.customercommandservice.commands;

import java.util.Objects;

public class CreateCustomerCommand {

    private String id;
    private String nom;
    private String adresse;
    private String email;
    private String telephone;

    public CreateCustomerCommand() {
    }

    public CreateCustomerCommand(
            String id,
            String nom,
            String adresse,
            String email,
            String telephone
    ) {
        this.id = Objects.requireNonNull(id);
        this.nom = Objects.requireNonNull(nom);
        this.adresse = adresse;
        this.email = Objects.requireNonNull(email);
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
