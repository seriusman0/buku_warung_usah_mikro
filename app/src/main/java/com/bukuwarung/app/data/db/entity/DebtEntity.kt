package com.bukuwarung.app.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bukuwarung.app.domain.model.Debt
import com.bukuwarung.app.domain.model.DebtType

@Entity(tableName = "debt", indices = [Index("personName"), Index("date")])
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val amount: Long,
    val description: String,
    val type: String,
    val date: Long,
    val isPaid: Boolean
) {
    fun toDomain() = Debt(id, personName, amount, description, DebtType.valueOf(type), date, isPaid)

    companion object {
        fun fromDomain(d: Debt) = DebtEntity(d.id, d.personName, d.amount, d.description, d.type.name, d.date, d.isPaid)
    }
}
