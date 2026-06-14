package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.ClassSchedule
import com.example.data.Event
import com.example.data.Teacher
import com.example.ui.theme.*

// Les onglets de l'application
enum class AppTab(val title: String, val icon: ImageVector) {
    AGENDA("Agenda", Icons.Default.Event),
    EDT("Emplois du Temps", Icons.Default.CalendarToday),
    TEACHERS("Enseignants", Icons.Default.People)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(AppTab.AGENDA) }
    val isAdminMode by viewModel.isAdminMode.collectAsState()

    // Dialogues d'authentification et d'ajout
    var showLoginDialog by remember { mutableStateOf(false) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAddTeacherDialog by remember { mutableStateOf(false) }
    var showAddScheduleDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "ESPA TELECOM",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Agenda & Vie du Département",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Light),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "T",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 18.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (isAdminMode) {
                                viewModel.setAdminMode(false)
                                Toast.makeText(context, "Mode Admin déconnecté", Toast.LENGTH_SHORT).show()
                            } else {
                                showLoginDialog = true
                            }
                        },
                        modifier = Modifier.testTag("admin_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isAdminMode) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = "Admin Mode Toggle",
                            tint = if (isAdminMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                AppTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                        label = { Text(text = tab.title, fontWeight = FontWeight.Medium, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (isAdminMode) {
                FloatingActionButton(
                    onClick = {
                        when (currentTab) {
                            AppTab.AGENDA -> showAddEventDialog = true
                            AppTab.TEACHERS -> showAddTeacherDialog = true
                            AppTab.EDT -> showAddScheduleDialog = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("global_fab_add")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Ajouter")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Bannière Admin actif
            if (isAdminMode) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mode Administrateur Actif",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                        TextButton(onClick = { viewModel.setAdminMode(false) }) {
                            Text("Quitter", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Affichage du contenu de l'onglet actif
            Box(modifier = Modifier.fillMaxSize()) {
                when (currentTab) {
                    AppTab.AGENDA -> AgendaScreen(viewModel = viewModel)
                    AppTab.EDT -> EdtScreen(viewModel = viewModel)
                    AppTab.TEACHERS -> TeachersScreen(viewModel = viewModel)
                }
            }
        }
    }

    // Dialogue d'identification l'Admin
    if (showLoginDialog) {
        AdminLoginDialog(
            onDismiss = { showLoginDialog = false },
            onSubmit = { password ->
                val ok = viewModel.verifyPassword(password)
                if (ok) {
                    showLoginDialog = false
                    Toast.makeText(context, "Mode Admin Activé !", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Mot de passe incorrect (Indice: 'espa')", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    // Dialogues d'ajout de contenu
    if (showAddEventDialog) {
        AddEditEventDialog(
            onDismiss = { showAddEventDialog = false },
            onSave = { title, type, date, time, location, cost, desc, speaker, imgUrl ->
                viewModel.addEvent(title, type, date, time, location, cost, desc, speaker, imgUrl)
                showAddEventDialog = false
                Toast.makeText(context, "Événement ajouté !", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showAddTeacherDialog) {
        AddEditTeacherDialog(
            onDismiss = { showAddTeacherDialog = false },
            onSave = { name, email, phone, subjects, details, color ->
                viewModel.addTeacher(name, email, phone, subjects, details, color)
                showAddTeacherDialog = false
                Toast.makeText(context, "Enseignant ajouté !", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showAddScheduleDialog) {
        AddEditScheduleDialog(
            selectedClass = viewModel.selectedClass.value,
            onDismiss = { showAddScheduleDialog = false },
            onSave = { classL, day, slot, subj, teach, room ->
                viewModel.addSchedule(classL, day, slot, subj, teach, room)
                showAddScheduleDialog = false
                Toast.makeText(context, "Créneau d'emploi du temps ajouté !", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// ==========================================
// 1. SERVICES & COMPOSANTS DE L'ONGLET AGENDA
// ==========================================

@Composable
fun AgendaScreen(viewModel: MainViewModel) {
    val events by viewModel.events.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    var selectedFilter by remember { mutableStateOf("Tous") }
    val filters = listOf("Tous", "Sport", "Conférence", "Excursion", "Autre Événement")

    // État d'édition d'événement
    var editingEvent by remember { mutableStateOf<Event?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Filtres de recherche
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(text = filter, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                )
            }
        }

        val filteredList = if (selectedFilter == "Tous") {
            events
        } else {
            events.filter { it.type == selectedFilter }
        }

        if (filteredList.isEmpty()) {
            EmptyStateView(
                title = "Aucun événement trouvé",
                subtitle = "Revenez plus tard ou ajoutez des événements si vous êtes modérateur.",
                icon = Icons.Default.EventNote
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredList, key = { it.id }) { event ->
                    EventCard(
                        event = event,
                        isAdmin = isAdminMode,
                        onEdit = { editingEvent = event },
                        onDelete = { viewModel.deleteEvent(event) }
                    )
                }
            }
        }
    }

    if (editingEvent != null) {
        AddEditEventDialog(
            event = editingEvent,
            onDismiss = { editingEvent = null },
            onSave = { title, type, date, time, location, cost, desc, speaker, imgUrl ->
                viewModel.updateEvent(
                    editingEvent!!.copy(
                        title = title,
                        type = type,
                        date = date,
                        time = time,
                        location = location,
                        cost = cost,
                        description = desc,
                        speakerOrPartner = speaker,
                        imageUri = imgUrl
                    )
                )
                editingEvent = null
            }
        )
    }
}

@Composable
fun EventCard(
    event: Event,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // Images par défaut Unsplash liées au type d'événement
    val fallbackImg = when (event.imageUri) {
        "sport" -> "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?w=500&auto=format&fit=crop"
        "conf" -> "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=500&auto=format&fit=crop"
        "excursion" -> "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=500&auto=format&fit=crop"
        "luban" -> "https://images.unsplash.com/photo-1488590528505-98d2b5aba04b?w=500&auto=format&fit=crop"
        else -> if (event.imageUri.startsWith("http")) event.imageUri else "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=500&auto=format&fit=crop"
    }

    val typeBgColor = when (event.type) {
        "Sport" -> Color(0xFFE3F2FD)
        "Conférence" -> Color(0xFFEDE7F6)
        "Excursion" -> Color(0xFFE8F5E9)
        else -> Color(0xFFFFF3E0)
    }

    val typeTextColor = when (event.type) {
        "Sport" -> Color(0xFF1E88E5)
        "Conférence" -> Color(0xFF5E35B1)
        "Excursion" -> Color(0xFF43A047)
        else -> Color(0xFFE65100)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_card_${event.id}")
    ) {
        Column {
            // Entête visuelle de l'événement
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                AsyncImage(
                    model = fallbackImg,
                    contentDescription = "Event Image representing original spot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Overlay de dégradé sombre
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                                startY = 50f
                            )
                        )
                )
                // Tag de type d'événement
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(typeBgColor)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = event.type.uppercase(),
                        color = typeTextColor,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // Affichage du coût en bas à droite
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    Text(
                        text = event.cost,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Corps du texte
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Date et heure
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = "Date",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${formatFrenchDate(event.date)} à ${event.time}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }

                // Lieu
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Lieu",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = event.location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Intervenant / Partenaire pour les Conférences
                if (event.speakerOrPartner.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Handshake,
                            contentDescription = "Partenaire",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Partenaire/Conférencier : ${event.speakerOrPartner}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Description détaillée
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Justify
                )

                // Menu d'actions d'administration
                if (isAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onEdit,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Éditer", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Modifier")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Supprimer")
                        }
                    }
                }
            }
        }
    }
}

// Formatage de date simple en français "2026-06-15" -> "15 Juin 2026"
fun formatFrenchDate(dateStr: String): String {
    val parts = dateStr.split("-")
    if (parts.size != 3) return dateStr
    val day = parts[2].toIntOrNull() ?: return dateStr
    val monthNum = parts[1].toIntOrNull() ?: return dateStr
    val year = parts[0]

    val months = listOf(
        "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
    )
    val monthName = if (monthNum in 1..12) months[monthNum - 1] else parts[1]
    return "$day $monthName $year"
}

// ==========================================
// 2. EMPLOI DU TEMPS ET MATIÈRES
// ==========================================

@Composable
fun EdtScreen(viewModel: MainViewModel) {
    val selectedClass by viewModel.selectedClass.collectAsState()
    val schedulesList by viewModel.filteredSchedules.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()

    // 13 classes demandées : L1, L2, L3, M1, M2, LP1, LP2, LP3, MP1, MP2, LP1 Luban, LP2 Luban, LP3 Luban
    val availableClasses = listOf(
        "L1", "L2", "L3", "M1", "M2", 
        "LP1", "LP2", "LP3", "MP1", "MP2", 
        "LP1 Luban", "LP2 Luban", "LP3 Luban"
    )

    var editingSchedule by remember { mutableStateOf<ClassSchedule?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontale du sélecteur de classe
        Text(
            text = "Filtrer par Niveau/Classe :",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
            color = MaterialTheme.colorScheme.onBackground
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(availableClasses) { classLevel ->
                val isSelected = selectedClass == classLevel
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .clickable { viewModel.setSelectedClass(classLevel) }
                        .testTag("class_filter_$classLevel"),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                    )
                ) {
                    Text(
                        text = classLevel,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Regroupement par jour
        val daysOfWeek = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi")

        if (schedulesList.isEmpty()) {
            EmptyStateView(
                title = "Pas de cours programmé pour $selectedClass",
                subtitle = "Activez le mode Admin pour rajouter des créneaux de cours à cette classe.",
                icon = Icons.Default.CalendarViewWeek
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Pour chaque jour de la semaine
                daysOfWeek.forEach { dayName ->
                    val coursesForDay = schedulesList.filter { it.dayOfWeek.lowercase() == dayName.lowercase() }
                    if (coursesForDay.isNotEmpty()) {
                        item {
                            DaySectionHeader(dayName = dayName)
                        }
                        items(coursesForDay, key = { it.id }) { schedule ->
                            ScheduleCard(
                                schedule = schedule,
                                isAdmin = isAdminMode,
                                onEdit = { editingSchedule = schedule },
                                onDelete = { viewModel.deleteSchedule(schedule) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (editingSchedule != null) {
        AddEditScheduleDialog(
            schedule = editingSchedule,
            selectedClass = selectedClass,
            onDismiss = { editingSchedule = null },
            onSave = { classL, day, slot, subj, teach, room ->
                viewModel.updateSchedule(
                    editingSchedule!!.copy(
                        classLevel = classL,
                        dayOfWeek = day,
                        timeSlot = slot,
                        subjectName = subj,
                        teacherName = teach,
                        classroom = room
                    )
                )
                editingSchedule = null
            }
        )
    }
}

@Composable
fun DaySectionHeader(dayName: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 18.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = dayName,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.width(8.dp))
        HorizontalDivider(
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ScheduleCard(
    schedule: ClassSchedule,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("schedule_card_${schedule.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bloc horaire à gauche
            Column(
                modifier = Modifier
                    .width(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = "Heure",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = schedule.timeSlot,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info de la matière au centre
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = schedule.subjectName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Prof",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = schedule.teacherName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MeetingRoom,
                        contentDescription = "Salle",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = schedule.classroom,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Gestion administrative
            if (isAdmin) {
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Éditer",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. ENSEIGNANTS DE LA FILIÈRE
// ==========================================

@Composable
fun TeachersScreen(viewModel: MainViewModel) {
    val teachersList by viewModel.teachers.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val context = LocalContext.current

    var editingTeacher by remember { mutableStateOf<Teacher?>(null) }

    if (teachersList.isEmpty()) {
        EmptyStateView(
            title = "Aucun enseignant enregistré",
            subtitle = "Profitez du mode Administrateur pour référencer les enseignants de la filière Telecom.",
            icon = Icons.Default.PeopleOutline
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(teachersList, key = { it.id }) { teacher ->
                TeacherCard(
                    teacher = teacher,
                    isAdmin = isAdminMode,
                    onCall = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${teacher.phone}"))
                        context.startActivity(intent)
                    },
                    onEmail = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:${teacher.email}")
                            putExtra(Intent.EXTRA_SUBJECT, "[ESPA Telecom] Contact Étudiant")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Pas de client email trouvé", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onEdit = { editingTeacher = teacher },
                    onDelete = { viewModel.deleteTeacher(teacher) }
                )
            }
        }
    }

    if (editingTeacher != null) {
        AddEditTeacherDialog(
            teacher = editingTeacher,
            onDismiss = { editingTeacher = null },
            onSave = { name, email, phone, subjects, details, color ->
                viewModel.updateTeacher(
                    editingTeacher!!.copy(
                        name = name,
                        email = email,
                        phone = phone,
                        subjects = subjects,
                        details = details,
                        avatarColor = color
                    )
                )
                editingTeacher = null
            }
        )
    }
}

@Composable
fun TeacherCard(
    teacher: Teacher,
    isAdmin: Boolean,
    onCall: () -> Unit,
    onEmail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("teacher_card_${teacher.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar rond de couleur personnalisée
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(teacher.avatarColor)),
                    contentAlignment = Alignment.Center
                ) {
                    val initial = teacher.name.removePrefix("Prof. ").removePrefix("Dr. ").removePrefix("M. ").removePrefix("Mme ").take(1)
                    Text(
                        text = initial.uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Nom et titre
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = teacher.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = teacher.details,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Liste des matières
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f))
                    .padding(8.dp)
            ) {
                Text(
                    text = "Cours & Spécialités :",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = teacher.subjects,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Boutons d'action et contact
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Email bouton
                    OutlinedButton(
                        onClick = onEmail,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Email", fontSize = 12.sp)
                    }

                    // Téléphone bouton
                    OutlinedButton(
                        onClick = onCall,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = "Téléphone", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Appeler", fontSize = 12.sp)
                    }
                }

                // Édition administrative
                if (isAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = onEdit) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Éditer", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = onDelete) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. DIALOGUES ET MODALES (ADMIN & CRUD)
// ==========================================

@Composable
fun AdminLoginDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Lock, contentDescription = "Sécurité", tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Accès Administrateur", fontWeight = FontWeight.Black)
            }
        },
        text = {
            Column {
                Text(
                    text = "Veuillez entrer le mot de passe de l'association pour activer les droits de modification.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mot de passe") },
                    placeholder = { Text("espa") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Astuce: Saisissez 'espa' comme mot de passe pour tester.",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(password) },
                modifier = Modifier.testTag("admin_submit_password")
            ) {
                Text("Se connecter")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEventDialog(
    event: Event? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(event?.title ?: "") }
    var selectedType by remember { mutableStateOf(event?.type ?: "Sport") }
    var date by remember { mutableStateOf(event?.date ?: "2026-06-15") }
    var time by remember { mutableStateOf(event?.time ?: "14:00") }
    var location by remember { mutableStateOf(event?.location ?: "") }
    var cost by remember { mutableStateOf(event?.cost ?: "Gratuit") }
    var description by remember { mutableStateOf(event?.description ?: "") }
    var speaker by remember { mutableStateOf(event?.speakerOrPartner ?: "") }
    var imageUri by remember { mutableStateOf(event?.imageUri ?: "") }

    val eventTypes = listOf("Sport", "Conférence", "Excursion", "Autre Événement")
    var dropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (event == null) "Ajouter un Événement" else "Modifier l'Événement",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Champ Titre
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nom de l'événement") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Type d'événement drop-down
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedType,
                        onValueChange = {},
                        label = { Text("Catégorie") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        eventTypes.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    selectedType = selectionOption
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Date et Heure
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (AAAA-MM-JJ)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Heure (HH:MM)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Lieu et Coût
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lieu (ex: Terrain ESPA, Amphi)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it },
                    label = { Text("Coût / Participation (ex: Gratuit, 5000 Ar)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Intervenant / Partenaire
                OutlinedTextField(
                    value = speaker,
                    onValueChange = { speaker = it },
                    label = { Text("Intervenant / Partenaire (Optionnel)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // URL de l'image (visuel du lieu)
                OutlinedTextField(
                    value = imageUri,
                    onValueChange = { imageUri = it },
                    label = { Text("URL de l'image (Rendu Visuel / Lieu)") },
                    placeholder = { Text("https://image-url.com/spot.jpg") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text(
                    text = "Laissez vide pour utiliser l'illustration par défaut (sport, conf, excursion).",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description de l'activité") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Actions boutons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && location.isNotBlank()) {
                                onSave(title, selectedType, date, time, location, cost, description, speaker, imageUri)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditTeacherDialog(
    teacher: Teacher? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf(teacher?.name ?: "") }
    var email by remember { mutableStateOf(teacher?.email ?: "") }
    var phone by remember { mutableStateOf(teacher?.phone ?: "") }
    var subjects by remember { mutableStateOf(teacher?.subjects ?: "") }
    var details by remember { mutableStateOf(teacher?.details ?: "") }
    val avatarColor by remember { mutableStateOf(teacher?.avatarColor ?: 0xFF1E88E5.toInt()) }

    val presetColors = listOf(0xFF1E88E5, 0xFFD81B60, 0xFF43A047, 0xFF8E24AA, 0xFFE65100, 0xFF00796B)
    var chosenColor by remember { mutableStateOf(avatarColor) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (teacher == null) "Ajouter un Enseignant" else "Modifier l'Enseignant",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom complet (ex: Prof. ...)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Titre / Rôle (ex: Maître de conférences)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Adresse Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Numéro Téléphone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = subjects,
                    onValueChange = { subjects = it },
                    label = { Text("Matières enseignées (séparées par virgule)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Choix de couleur d'avatar
                Text(
                    text = "Couleur du badge d'identité :",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    presetColors.forEach { colorHex ->
                        val isSelected = chosenColor == colorHex.toInt()
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(colorHex))
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { chosenColor = colorHex.toInt() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && subjects.isNotBlank()) {
                                onSave(name, email, phone, subjects, details, chosenColor)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScheduleDialog(
    schedule: ClassSchedule? = null,
    selectedClass: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var classL by remember { mutableStateOf(schedule?.classLevel ?: selectedClass) }
    var day by remember { mutableStateOf(schedule?.dayOfWeek ?: "Lundi") }
    var timeSlot by remember { mutableStateOf(schedule?.timeSlot ?: "08:00 - 10:00") }
    var subjectName by remember { mutableStateOf(schedule?.subjectName ?: "") }
    var teacherName by remember { mutableStateOf(schedule?.teacherName ?: "") }
    var classroom by remember { mutableStateOf(schedule?.classroom ?: "") }

    val days = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi")
    val classes = listOf(
        "L1", "L2", "L3", "M1", "M2", 
        "LP1", "LP2", "LP3", "MP1", "MP2", 
        "LP1 Luban", "LP2 Luban", "LP3 Luban"
    )

    var classesDropdownExpanded by remember { mutableStateOf(false) }
    var daysDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (schedule == null) "Ajouter un Cours" else "Modifier le Cours",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Niveau de classe
                ExposedDropdownMenuBox(
                    expanded = classesDropdownExpanded,
                    onExpandedChange = { classesDropdownExpanded = !classesDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = classL,
                        onValueChange = {},
                        label = { Text("Niveau d'études") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classesDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = classesDropdownExpanded,
                        onDismissRequest = { classesDropdownExpanded = false }
                    ) {
                        classes.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    classL = option
                                    classesDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Jour de la semaine
                ExposedDropdownMenuBox(
                    expanded = daysDropdownExpanded,
                    onExpandedChange = { daysDropdownExpanded = !daysDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = day,
                        onValueChange = {},
                        label = { Text("Jour de la semaine") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = daysDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = daysDropdownExpanded,
                        onDismissRequest = { daysDropdownExpanded = false }
                    ) {
                        days.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    day = option
                                    daysDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Créneau horaire
                OutlinedTextField(
                    value = timeSlot,
                    onValueChange = { timeSlot = it },
                    label = { Text("Créneau horaire (ex: 08:00 - 10:00)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Matière
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Nom de la matière") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Enseignant
                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    label = { Text("Enseignant (ex: Dr. Randria)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Salle de cours
                OutlinedTextField(
                    value = classroom,
                    onValueChange = { classroom = it },
                    label = { Text("Salle (ex: Salle 104, Amphi)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (subjectName.isNotBlank() && classroom.isNotBlank()) {
                                onSave(classL, day, timeSlot, subjectName, teacherName, classroom)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

// Composant d'état vide
@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    icon: ImageVector
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
              )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}
