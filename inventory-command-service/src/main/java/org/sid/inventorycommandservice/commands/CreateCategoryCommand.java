package org.sid.inventorycommandservice.commands;

public class CreateCategoryCommand {

    private String id;
    private String nom;
    private String description;

    public CreateCategoryCommand() {}

    public CreateCategoryCommand(
            String id, String nom, String description) {
        this.id = id;
        this.nom = nom;
        this.description = description;
    }

    public String id() { return id; }
    public String nom() { return nom; }
    public String description() { return description; }
}