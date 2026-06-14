package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Représente un événement de la filière Télécommunication (Sport, Conférence, Excursion, Événement)
 */
@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "Sport", "Conférence", "Excursion", "Autre Événement"
    val date: String, // format: YYYY-MM-DD
    val time: String, // format: HH:MM
    val location: String,
    val cost: String, // e.g., "Gratuit" ou "5000 Ar"
    val description: String,
    val speakerOrPartner: String = "", // Intervenant ou partenaire (pour les conférences)
    val imageUri: String = "" // URL d'image ou placeholder prédéfini (ex: "sport", "conf", "excursion", "party")
)

/**
 * Représente un enseignant du département Télécommunication de l'ESPA
 */
@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val subjects: String, // Matières enseignées, séparées par des virgules
    val details: String, // Titre, bureau ou autres infos
    val avatarColor: Int = 0xFF5D3FD3.toInt() // Couleur hex pour l'avatar par défaut
)

/**
 * Représente un créneau d'emploi du temps pour une classe donnée
 */
@Entity(tableName = "class_schedules")
data class ClassSchedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classLevel: String, // "L1", "L2", "L3", "M1", "M2", "LP1", "LP2", "LP3", "MP1", "MP2", "LP1 Luban", "LP2 Luban", "LP3 Luban"
    val dayOfWeek: String, // "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"
    val timeSlot: String, // e.g. "08:00 - 10:00", "10:15 - 12:15", "14:00 - 16:00"
    val subjectName: String,
    val teacherName: String,
    val classroom: String // Salle de cours (ex: "Salle 12", "Amphi Télécom")
)
