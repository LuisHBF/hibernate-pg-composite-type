package com.example.composytetype.entity;

import com.example.composytetype.domain.Translation;
import com.example.composytetype.domain.TranslationCompositeUserType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.CompositeType;

import java.time.LocalDateTime;

@Entity
@Table(name = "product")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CompositeType(TranslationCompositeUserType.class)
    @AttributeOverrides({
        @AttributeOverride(name = "defaultName",  column = @Column(name = "default_name")),
        @AttributeOverride(name = "translations", column = @Column(name = "name_translations"))
    })
    private Translation name;

    @Column(name = "row_created_at")
    private LocalDateTime rowCreatedAt;

    @PrePersist
    private void prePersist() {
        if (rowCreatedAt == null) {
            rowCreatedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Translation getName() {
        return name;
    }

    public void setName(Translation name) {
        this.name = name;
    }

    public LocalDateTime getRowCreatedAt() {
        return rowCreatedAt;
    }

    public void setRowCreatedAt(LocalDateTime rowCreatedAt) {
        this.rowCreatedAt = rowCreatedAt;
    }
}
