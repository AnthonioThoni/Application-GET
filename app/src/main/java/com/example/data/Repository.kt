package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class Repository(private val appDao: AppDao) {

    // streams of data
    val allEvents: Flow<List<Event>> = appDao.getAllEvents()
    val allTeachers: Flow<List<Teacher>> = appDao.getAllTeachers()
    val allSchedules: Flow<List<ClassSchedule>> = appDao.getAllSchedules()

    fun getSchedulesForClass(classLevel: String): Flow<List<ClassSchedule>> {
        return appDao.getSchedulesForClass(classLevel)
    }

    // mutations
    suspend fun insertEvent(event: Event) = appDao.insertEvent(event)
    suspend fun updateEvent(event: Event) = appDao.updateEvent(event)
    suspend fun deleteEvent(event: Event) = appDao.deleteEvent(event)

    suspend fun insertTeacher(teacher: Teacher) = appDao.insertTeacher(teacher)
    suspend fun updateTeacher(teacher: Teacher) = appDao.updateTeacher(teacher)
    suspend fun deleteTeacher(teacher: Teacher) = appDao.deleteTeacher(teacher)

    suspend fun insertSchedule(schedule: ClassSchedule) = appDao.insertSchedule(schedule)
    suspend fun updateSchedule(schedule: ClassSchedule) = appDao.updateSchedule(schedule)
    suspend fun deleteSchedule(schedule: ClassSchedule) = appDao.deleteSchedule(schedule)

    /**
     * Pré-remplit la base de données s'il n'y a pas encore d'enseignants enregistrés.
     */
    suspend fun prepopulateDatabaseIfNeeded() {
        // On vérifie si la base est vide en lisant les enseignants
        val teachersList = appDao.getAllTeachers().first()
        if (teachersList.isEmpty()) {
            // 1. Ajouter les enseignants par défaut
            val defaultTeachers = listOf(
                Teacher(
                    name = "Prof. Jean de Dieu RAKOTOMALALA",
                    email = "jdr.rakoto@espa.mg",
                    phone = "+261 34 11 234 56",
                    subjects = "Réseaux Mobiles (Cellulaire & IoT), Télécommunications Spatiales",
                    details = "Chef de Mention Télécommunication, Bureau d'Études RDC",
                    avatarColor = 0xFF1E88E5.toInt() // Blue
                ),
                Teacher(
                    name = "Mme Andry HARIVELO",
                    email = "andry.harivelo@espa.mg",
                    phone = "+261 32 45 612 89",
                    subjects = "Traitement Numérique du Signal, Fibres Optiques",
                    details = "Maitre de Conférences, Responsable de laboratoire de transmission",
                    avatarColor = 0xFFD81B60.toInt() // Pink
                ),
                Teacher(
                    name = "M. Tojo RAZAFIMAHATRATRA",
                    email = "tojo.razaf@espa.mg",
                    phone = "+261 33 89 741 23",
                    subjects = "Programmation Android & Kotlin, Réseaux LAN/WAN & Routing",
                    details = "Enseignant-vacataire, Ingénieur Réseaux Cisco CCIE",
                    avatarColor = 0xFF43A047.toInt() // Green
                ),
                Teacher(
                    name = "Dr. Voahangy RABE",
                    email = "voahangy.rabe@espa.mg",
                    phone = "+261 34 56 789 12",
                    subjects = "Sécurité Ferroviaire et Systèmes Embarqués",
                    details = "Docteur en Électronique industrielle, Bâtiment d'Électronique",
                    avatarColor = 0xFF8E24AA.toInt() // Purple
                ),
                Teacher(
                    name = "Ing. Marc LUBAN-PARTNER",
                    email = "marc.luban@china-partner.com",
                    phone = "+261 38 12 345 67",
                    subjects = "Systèmes 5G & Huawei Enterprise, Ateliers Pratiques Luban",
                    details = "Coordinateur des Ateliers Luban de l'ESPA (Coopération Sino-Malgache)",
                    avatarColor = 0xFFE65100.toInt() // Orange
                )
            )
            for (t in defaultTeachers) {
                appDao.insertTeacher(t)
            }

            // 2. Ajouter les événements de l'association par défaut
            val defaultEvents = listOf(
                Event(
                    title = "Tournoi d'ouverture : Foot Interclasses Telecom",
                    type = "Sport",
                    date = "2026-06-15",
                    time = "14:00",
                    location = "Terrain de Foot - ESPA Vontovorona",
                    cost = "Entrée Libre (500 Ar pour supporters)",
                    description = "Le grand match d'ouverture opposant les nouveaux L1 aux Master 2 (M2) Télécom. Ambiance assurée par les supporters de l'association !",
                    imageUri = "sport"
                ),
                Event(
                    title = "Conférence : Les opportunités de la 5G à Madagascar",
                    type = "Conférence",
                    date = "2026-06-22",
                    time = "09:00",
                    location = "Amphithéâtre Télécom - ESPA Vontovorona",
                    cost = "Gratuit pour les étudiants de l'ESPA",
                    description = "Conférence animée par les experts techniques d'Orange Madagascar et Telma sur le déploiement de la 5G, l'IoT et les opportunités professionnelles.",
                    speakerOrPartner = "Orange & Telma Madagascar",
                    imageUri = "conf"
                ),
                Event(
                    title = "Excursion de Fin d'Année : Voyage d'étude à Mantasoa",
                    type = "Excursion",
                    date = "2026-07-11",
                    time = "06:00",
                    location = "Départ : Hall ESPA, Destination : Mantasoa",
                    cost = "25 000 Ariary (Transport, Déjeuner, Activités inclus)",
                    description = "Visite d'installations de transmission hertzienne suivie d'un pique-nique convivial au lac de Mantasoa pour resserrer les liens inter-promo !",
                    imageUri = "excursion"
                ),
                Event(
                    title = "Atelier Pratique Luban : Cérémonie d'ouverture",
                    type = "Autre Événement",
                    date = "2026-06-10",
                    time = "10:00",
                    location = "Laboratoire Luban Workshop, Bâtiment d'Électronique",
                    cost = "Réservé aux classes LP Luban, M1 & M2",
                    description = "Inauguration officielle des nouveaux équipements de routage et transmission Télécom de l'Atelier Luban pour l'année universitaire.",
                    speakerOrPartner = "Filière Télécom & Partenaires Chinois",
                    imageUri = "luban"
                )
            )
            for (ev in defaultEvents) {
                appDao.insertEvent(ev)
            }

            // 3. Ajouter des emplois du temps de test par défaut
            // Les classes exigées : L1, L2, L3, M1, M2, LP1, LP2, LP3, MP1, MP2, LP1 Luban, LP2 Luban, LP3 Luban
            val defaultSchedules = listOf(
                // L1
                ClassSchedule(
                    classLevel = "L1",
                    dayOfWeek = "Lundi",
                    timeSlot = "08:00 - 10:00",
                    subjectName = "Algèbre & Analyse Mathématique I",
                    teacherName = "Prof. Rakoto (Maths)",
                    classroom = "Salle S12 - Bâtiment Poly"
                ),
                ClassSchedule(
                    classLevel = "L1",
                    dayOfWeek = "Lundi",
                    timeSlot = "10:15 - 12:15",
                    subjectName = "Introduction à la Télécommunication",
                    teacherName = "Prof. Jean de Dieu RAKOTOMALALA",
                    classroom = "Amphi Télécom"
                ),
                ClassSchedule(
                    classLevel = "L1",
                    dayOfWeek = "Mercredi",
                    timeSlot = "14:00 - 16:00",
                    subjectName = "Algorithmique & Structures de Données",
                    teacherName = "Mme Andry HARIVELO",
                    classroom = "Salle Labo Informatique"
                ),

                // L2
                ClassSchedule(
                    classLevel = "L2",
                    dayOfWeek = "Mardi",
                    timeSlot = "08:00 - 10:00",
                    subjectName = "Propagation des Ondes Électromagnétiques",
                    teacherName = "Mme Andry HARIVELO",
                    classroom = "Salle S3 - Électronique"
                ),
                ClassSchedule(
                    classLevel = "L2",
                    dayOfWeek = "Jeudi",
                    timeSlot = "14:00 - 16:00",
                    subjectName = "Réseaux locaux de Télécommunication (LAN)",
                    teacherName = "M. Tojo RAZAFIMAHATRATRA",
                    classroom = "Labo Réseau ESPA"
                ),

                // L3
                ClassSchedule(
                    classLevel = "L3",
                    dayOfWeek = "Mercredi",
                    timeSlot = "08:00 - 10:00",
                    subjectName = "Systèmes de Transmission Analogique & Numérique",
                    teacherName = "Prof. Jean de Dieu RAKOTOMALALA",
                    classroom = "Amphi Télécom"
                ),

                // M1
                ClassSchedule(
                    classLevel = "M1",
                    dayOfWeek = "Jeudi",
                    timeSlot = "10:15 - 12:15",
                    subjectName = "Développement d'Applications Mobiles Android (Kotlin)",
                    teacherName = "M. Tojo RAZAFIMAHATRATRA",
                    classroom = "Labo de Programmation"
                ),

                // LP1 Luban
                ClassSchedule(
                    classLevel = "LP1 Luban",
                    dayOfWeek = "Mardi",
                    timeSlot = "10:15 - 12:15",
                    subjectName = "Technologie Huawei Routing & Switching IP",
                    teacherName = "Ing. Marc LUBAN-PARTNER",
                    classroom = "Laboratoire Luban Workshop"
                ),
                ClassSchedule(
                    classLevel = "LP1 Luban",
                    dayOfWeek = "Jeudi",
                    timeSlot = "08:00 - 10:00",
                    subjectName = "Transmission par Fibres Optiques Pratique",
                    teacherName = "Mme Andry HARIVELO",
                    classroom = "Laboratoire Luban"
                )
            )
            for (sch in defaultSchedules) {
                appDao.insertSchedule(sch)
            }
        }
    }
}
