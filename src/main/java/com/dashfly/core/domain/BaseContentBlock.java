package com.dashfly.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class BaseContentBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    protected int sortOrder;

    @Column(nullable = false)
    protected String type; // "text", "image"

    @Column(nullable = false, columnDefinition = "TEXT")
    protected String value;
}