package com.rental.vehicle.model;

public class VehicleType {
    private int typeId;
    private String typeName;
    private String description;

    // Default constructor
    public VehicleType() {
    }

    // Constructor with essential fields
    public VehicleType(String typeName, String description) {
        this.typeName = typeName;
        this.description = description;
    }

    // Constructor with all fields
    public VehicleType(int typeId, String typeName, String description) {
        this.typeId = typeId;
        this.typeName = typeName;
        this.description = description;
    }

    // Getters and Setters
    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "VehicleType{" +
                "typeId=" + typeId +
                ", typeName='" + typeName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}