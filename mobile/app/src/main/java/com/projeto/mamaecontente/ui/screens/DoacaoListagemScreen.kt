package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.projeto.mamaecontente.domain.model.Genero
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.TopActionPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.components.WarmFilterChip
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorContainerWarm
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.WarningContainer
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.DoacaoUiState
import com.projeto.mamaecontente.ui.viewmodel.DoacaoViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoacaoListagemScreen(
    navController: NavController,
    viewModel: DoacaoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val doacoes by viewModel.doacoes.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var selectedCategoria by remember { mutableStateOf<String?>(null) }
    var selectedGenero by remember { mutableStateOf<Genero?>(null) }
    var selectedTamanho by remember { mutableStateOf<Tamanho?>(null) }

    LaunchedEffect(Unit) {
        viewModel.getDoacoes()
    }

    LaunchedEffect(searchQuery) {
        delay(300)
        debouncedQuery = searchQuery
    }

    val categoriasDisponiveis = remember(doacoes) {
        doacoes.map { it.categoria.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }

    val hasActiveFilters = selectedCategoria != null ||
        selectedGenero != null ||
        selectedTamanho != null ||
        debouncedQuery.isNotBlank()

    val filteredDoacoes = remember(doacoes, debouncedQuery, selectedCategoria, selectedGenero, selectedTamanho) {
        val cleanQuery = debouncedQuery.trim()
        doacoes.filter { item ->
            val matchQuery = cleanQuery.isBlank() ||
                item.nome.contains(cleanQuery, ignoreCase = true) ||
                item.categoria.contains(cleanQuery, ignoreCase = true)
            val matchCategoria = selectedCategoria == null ||
                item.categoria.trim().equals(selectedCategoria, ignoreCase = true)
            val matchGenero = selectedGenero == null || item.genero == selectedGenero
            val matchTamanho = selectedTamanho == null || item.tamanho == selectedTamanho
            matchQuery && matchCategoria && matchGenero && matchTamanho
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Estoque de Doações",
                navController = navController,
                actions = {
                    TopActionPill(
                        label = "Doação",
                        icon = Icons.Default.Add,
                        onClick = { navController.navigate(Screen.DoacaoCadastro.route) }
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar doação..."
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasActiveFilters) {
                    item(key = "clear_filters") {
                        AssistChip(
                            onClick = {
                                searchQuery = ""
                                debouncedQuery = ""
                                selectedCategoria = null
                                selectedGenero = null
                                selectedTamanho = null
                            },
                            label = { Text("Limpar") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
                items(categoriasDisponiveis, key = { "cat_${it.lowercase()}" }) { categoria ->
                    val selected = selectedCategoria.equals(categoria, ignoreCase = true)
                    WarmFilterChip(
                        label = categoria,
                        selected = selected,
                        onClick = { selectedCategoria = if (selected) null else categoria }
                    )
                }
                items(Genero.entries, key = { "gen_${it.name}" }) { genero ->
                    val selected = selectedGenero == genero
                    WarmFilterChip(
                        label = genero.descricao,
                        selected = selected,
                        onClick = { selectedGenero = if (selected) null else genero }
                    )
                }
                items(Tamanho.entries, key = { "tam_${it.name}" }) { tamanho ->
                    val selected = selectedTamanho == tamanho
                    WarmFilterChip(
                        label = tamanho.descricao,
                        selected = selected,
                        onClick = { selectedTamanho = if (selected) null else tamanho }
                    )
                }
            }

            val pullToRefreshState = rememberPullToRefreshState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .nestedScroll(pullToRefreshState.nestedScrollConnection)
            ) {
                when (uiState) {
                    is DoacaoUiState.Loading -> {
                        if (!pullToRefreshState.isRefreshing) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is DoacaoUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.Inventory2,
                                title = "Erro ao carregar doações",
                                message = (uiState as DoacaoUiState.Error).message,
                                actionLabel = "Tentar novamente",
                                onAction = { viewModel.getDoacoes() }
                            )
                        }
                    }
                    else -> {
                        if (filteredDoacoes.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.Inventory2,
                                    title = "Nenhum item encontrado",
                                    message = if (hasActiveFilters) {
                                        "Nenhum item corresponde aos filtros selecionados."
                                    } else {
                                        "Cadastre itens recebidos para montar os kits de enxoval."
                                    },
                                    actionLabel = if (hasActiveFilters) "Limpar filtros" else null,
                                    onAction = if (hasActiveFilters) {
                                        {
                                            searchQuery = ""
                                            debouncedQuery = ""
                                            selectedCategoria = null
                                            selectedGenero = null
                                            selectedTamanho = null
                                        }
                                    } else null
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredDoacoes, key = { it.id ?: it.hashCode() }) { doacao ->
                                    DoacaoItemCard(
                                        doacao = doacao,
                                        onClick = {
                                            doacao.id?.let { id ->
                                                navController.navigate("${Screen.DoacaoEdicao.route}/$id")
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (pullToRefreshState.isRefreshing) {
                    PullToRefreshContainer(
                        state = pullToRefreshState,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }

            LaunchedEffect(pullToRefreshState.isRefreshing) {
                if (pullToRefreshState.isRefreshing) {
                    viewModel.getDoacoes()
                }
            }

            LaunchedEffect(uiState) {
                if (uiState !is DoacaoUiState.Loading) {
                    pullToRefreshState.endRefresh()
                }
            }
        }
    }
}

@Composable
fun DoacaoItemCard(doacao: ItemDoacao, onClick: () -> Unit) {
    val (qtyLabel, qtyBg, qtyFg) = when {
        doacao.quantidadeEstoque <= 0 -> Triple("Esgotado", ErrorContainerWarm, ErrorTerracotta)
        doacao.quantidadeEstoque < 3 -> Triple("Baixo • ${doacao.quantidadeEstoque}", WarningContainer, OnWarningContainer)
        else -> Triple("${doacao.quantidadeEstoque} un.", SuccessContainer, SuccessGreen)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryContainerWarm),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = BrownPrimary.copy(alpha = 0.6f),
                    modifier = Modifier.size(28.dp)
                )
                if (!doacao.urlImagem.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(doacao.urlImagem)
                            .crossfade(true)
                            .build(),
                        contentDescription = doacao.nome,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doacao.nome,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(doacao.categoria)
                        append(" • ")
                        append(doacao.genero.descricao)
                        doacao.tamanho?.let { append(" • ${it.descricao}") }
                    },
                    fontSize = 12.sp,
                    color = TextMutedBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                StatusPill(text = qtyLabel, containerColor = qtyBg, contentColor = qtyFg)
            }
        }
    }
}
