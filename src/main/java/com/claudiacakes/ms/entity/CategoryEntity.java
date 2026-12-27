package com.claudiacakes.ms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories")
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "display_name", nullable = false, length = 150)
    private String displayName = "";

    protected CategoryEntity() {}

    public CategoryEntity(Long id, String name, String displayName) {
        this.id = id;
        this.name = name;
        this.displayName = displayName != null ? displayName : "";
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String resolveDisplayName() {
        return (displayName != null && !displayName.isBlank()) ? displayName : name;
    }
}
