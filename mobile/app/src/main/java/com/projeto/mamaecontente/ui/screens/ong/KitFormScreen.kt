package com.projeto.mamaecontente.ui.screens.ong

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.GestanteListUiState
import com.projeto.mamaecontente.ui.viewmodel.GestanteListViewModel
import com.projeto.mamaecontente.ui.viewmodel.KitCriarUiState
import com.projeto.mamaecontente.ui.viewmodel.KitCriarViewModel
import com.projeto.mamaecontente.util.FormatUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun KitFormScreen(
    navController: NavController,
    kitCriarViewModel: KitCriarViewModel = hiltViewModel(),
    gestanteViewModel: GestanteListViewModel = hiltViewModel()
) {
    val uiState by gestanteViewModel.uiState.collectAsState()
    val criarState by kitCriarViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { gestanteViewModel.load() }

    LaunchedEffect(criarState) {
        when (criarState) {
            is KitCriarUiState.Success -> {
                val kitId = (criarState as KitCriarUiState.Success).kitId
                navController.navigate("${Screen.KitDetail.route}/$kitId") {
                    popUpTo(Screen.KitForm.route) { inclusive = true }
                }
            }
            is KitCriarUiState.Error -> {
                scope.launch { snackbarHostState.showSnackbar((criarState as KitCriarUiState.Error).message) }
            }
            else -> {}
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }

    LaunchedEffect(searchQuery) {
        delay(300)
        debouncedQuery = searchQuery
    }

    val filteredGestantes = remember(uiState, debouncedQuery) {
        val state = uiState
        if (state is GestanteListUiState.Success) {
            if (debouncedQuery.isBlank()) state.list
            else state.list.filter { it.nome.contains(debouncedQuery, ignoreCase = true) }
        } else emptyList()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DefaultTopAppBar(
                title = "Novo Kit Enxoval",
                navController = navController
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            Text(
                text = "Selecione a gestante para iniciar a montagem do kit:",
                fontSize = 13.sp,
                color = TextMutedBrown,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar gestante..."
            )

            when (uiState) {
                is GestanteListUiState.Loading -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is GestanteListUiState.Error -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        WarmEmptyState(
                            icon = Icons.Default.CardGiftcard,
                            title = "Erro ao carregar gestantes",
                            message = (uiState as GestanteListUiState.Error).message,
                            actionLabel = "Tentar novamente",
                            onAction = { gestanteViewModel.load() }
                        )
                    }
                }
                else -> {
                    if (filteredGestantes.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.CardGiftcard,
                                title = "Nenhuma gestante encontrada",
                                message = "Cadastre uma gestante primeiro para vincular um kit enxoval."
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredGestantes, key = { it.id }) { gestante ->
                                val loading = criarState is KitCriarUiState.Loading
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !loading) { kitCriarViewModel.criar(gestante.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = White),
                                    border = BorderStroke(1.dp, WarmOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = gestante.nome,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            if (!gestante.contato.isNullOrBlank()) {
                                                Text(
                                                    text = gestante.contato,
                                                    fontSize = 12.sp,
                                                    color = TextMutedBrown
                                                )
                                            }
                                        }
                                        if (loading) {
                                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                        } else {
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                StatusPill(
                                                    text = "DPP: ${FormatUtils.formatarDataSimples(gestante.dataPrevistaParto)}",
                                                    containerColor = PrimaryContainerWarm,
                                                    contentColor = TextPrimary
                                                )
                                                StatusPill(
                                                    text = "+ Criar Kit",
                                                    containerColor = BrownPrimary,
                                                    contentColor = White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (criarState is KitCriarUiState.Loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
