package com.task.multitenant.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreUpdate;

@MappedSuperclass
public class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant updatedAt;
    

   @PreUpdate
  public void preUpdate(){ this.updatedAt = Instant.now(); }


   public Long getId() {
    return id;
   }


   public void setId(Long id) {
    this.id = id;
   }


   public Instant getCreatedAt() {
    return createdAt;
   }


   public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
   }


   public Instant getUpdatedAt() {
    return updatedAt;
   }


   public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
   }



}