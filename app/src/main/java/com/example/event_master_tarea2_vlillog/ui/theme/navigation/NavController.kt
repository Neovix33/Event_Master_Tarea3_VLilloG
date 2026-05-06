package com.example.event_master_tarea2_vlillog.ui.theme.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.event_master_tarea2_vlillog.BottomBar
import com.example.event_master_tarea2_vlillog.R
import com.example.event_master_tarea2_vlillog.ui.theme.components.Category
import com.example.event_master_tarea2_vlillog.ui.theme.components.CategoryItem
import com.example.event_master_tarea2_vlillog.ui.theme.screen.NewCategoriaScreen
import com.example.event_master_tarea2_vlillog.ui.theme.viewmodel.EventViewModel
import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
data class SecondPage(val categoryId: Long, val categoryName: String)

@Serializable
object NewCategoria

@Serializable
data class EventDetail(val categoryId: Long, val eventTitle: String)

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val eventViewModel: EventViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(navController = navController, viewModel = eventViewModel)
        }
        composable<SecondPage> { backstackEntry ->
            val args = backstackEntry.toRoute<SecondPage>()
            SecondPageScreen(navController = navController, categoryId = args.categoryId, categoryName = args.categoryName, viewModel = eventViewModel)
        }
        composable<NewCategoria> {
            NewCategoriaScreen(navController = navController, viewModel = eventViewModel)
        }
        composable<EventDetail> { backstackEntry ->
            val args = backstackEntry.toRoute<EventDetail>()
            EventDetailScreen(navController = navController, categoryId = args.categoryId, eventTitle = args.eventTitle, viewModel = eventViewModel)
        }
    }
}

@Composable
fun HomeScreen(navController: NavHostController, viewModel: EventViewModel) {
    val categoriesState by viewModel.categoriesState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomBar(navController)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            Text(
                stringResource(id = R.string.titulo_inicio),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(12.dp)
            ) {
                items(categoriesState) { item ->
                    CategoryItem(Category(item.category.name)) {
                        navController.navigate(SecondPage(item.category.id, item.category.name))
                    }
                }
            }
        }
    }
}

@Composable
fun SecondPageScreen(navController: NavHostController, categoryId: Long, categoryName: String, viewModel: EventViewModel) {
    val categoriesState by viewModel.categoriesState.collectAsState()
    val categoryWithEvents = categoriesState.find { it.category.id == categoryId }
    
    var showDialog by remember { mutableStateOf(false) }
    var eventTitle by remember { mutableStateOf("") }
    var eventDescription by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf("") }

    // Estados para manejar errores visuales
    var titleError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Text(text = "Eventos de $categoryName", modifier = Modifier.padding(16.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { 
                showDialog = true 
                titleError = false
                dateError = false
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Evento")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            categoryWithEvents?.events?.let { events ->
                LazyColumn {
                    items(events) { event ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable {
                                navController.navigate(EventDetail(categoryId, event.title))
                            }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = event.title, fontWeight = FontWeight.Bold)
                                Text(text = event.date, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                confirmButton = {
                    Button(onClick = {
                        val isTitleEmpty = eventTitle.trim().isEmpty()
                        val isDateEmpty = eventDate.trim().isEmpty()

                        titleError = isTitleEmpty
                        dateError = isDateEmpty

                        if (!isTitleEmpty && !isDateEmpty) {
                            viewModel.addEventToCategory(categoryId, eventTitle.trim(), eventDescription.trim(), eventDate.trim())
                            eventTitle = ""
                            eventDescription = ""
                            eventDate = ""
                            showDialog = false
                        }
                    }) { Text("Agregar") }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                },
                title = { Text("Nuevo Evento") },
                text = {
                    Column {
                        TextField(
                            value = eventTitle, 
                            onValueChange = { 
                                eventTitle = it 
                                if (it.isNotEmpty()) titleError = false
                            }, 
                            label = { Text("Título") },
                            isError = titleError,
                            supportingText = { if (titleError) Text("El título es obligatorio", color = MaterialTheme.colorScheme.error) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = eventDescription, 
                            onValueChange = { eventDescription = it }, 
                            label = { Text("Descripción (Opcional)") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = eventDate, 
                            onValueChange = { 
                                eventDate = it 
                                if (it.isNotEmpty()) dateError = false
                            }, 
                            label = { Text("Fecha (ej: 12-10-2024)") },
                            isError = dateError,
                            supportingText = { if (dateError) Text("La fecha es obligatoria", color = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(navController: NavHostController, categoryId: Long, eventTitle: String, viewModel: EventViewModel) {
    val categoriesState by viewModel.categoriesState.collectAsState()
    val category = categoriesState.find { it.category.id == categoryId }
    val event = category?.events?.find { it.title == eventTitle }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        event?.let {
            Column(modifier = Modifier.padding(padding).padding(24.dp)) {
                Text(text = it.title, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(text = it.date, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = it.description)
            }
        }
    }
}
