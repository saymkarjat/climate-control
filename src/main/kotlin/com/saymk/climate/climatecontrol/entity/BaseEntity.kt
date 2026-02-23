package com.saymk.climate.climatecontrol.entity

import jakarta.persistence.Column
import jakarta.persistence.MappedSuperclass
import org.hibernate.annotations.CreationTimestamp
import java.time.ZonedDateTime

@MappedSuperclass
abstract class BaseEntity<T> {

    abstract val id: T

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    lateinit var createdDatetime: ZonedDateTime

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as BaseEntity<*>
        return id != null && id != 0 && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()
}