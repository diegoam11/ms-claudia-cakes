package com.claudiacakes.ms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "cakes")
public class CakeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "published_at")
    private OffsetDateTime publishedAt;

    @Column(name = "image_key", nullable = false, length = 255)
    private String imageKey;

    @Column(name = "display_order")
    private Double displayOrder;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "cake_categories",
            joinColumns = @JoinColumn(name = "cake_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    private Set<CategoryEntity> categories = new LinkedHashSet<>();

    protected CakeEntity() {}

    public CakeEntity(
            Long id,
            String name,
            OffsetDateTime publishedAt,
            String imageKey,
            Double displayOrder,
            Set<CategoryEntity> categories) {
        this.id = id;
        this.name = name;
        this.publishedAt = publishedAt;
        this.imageKey = imageKey;
        this.displayOrder = displayOrder;
        if (categories != null) {
            this.categories = new LinkedHashSet<>(categories);
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public OffsetDateTime getPublishedAt() {
        return publishedAt;
    }

    public String getImageKey() {
        return imageKey;
    }

    public Double getDisplayOrder() {
        return displayOrder;
    }

    public Set<CategoryEntity> getCategories() {
        return categories;
    }
}
