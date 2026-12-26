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
import androidx.compose.material.icons.filled.Inventory2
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
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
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
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoUiState
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoViewModel
import com.projeto.mamaecontente.util.FormatUtils
import kotlinx.coroutines.delay

private enum class EstoqueFiltro {
    TODOS,
    BAIXO,
    ESGOTADO
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtesanatoListagemScreen(
    navController: NavController,
    viewModel: ArtesanatoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val artesanatos by viewModel.artesanatos.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getArtesanatos()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Estoque",
                navController = navController,
                actions = {
                    TopActionPill(
                        label = "Novo",
                        icon = Icons.Default.Add,
                        onClick = { navController.navigate(Screen.ArtesanatoCadastro.route) }
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            var searchQuery by remember { mutableStateOf("") }
            var debouncedQuery by remember { mutableStateOf("") }
            var selectedFilter by remember { mutableStateOf(EstoqueFiltro.TODOS) }

            LaunchedEffect(searchQuery) {
                delay(300)
                debouncedQuery = searchQuery
            }

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar artesanato..."
            )

            val totalCount = artesanatos.size
            val baixoCount = remember(artesanatos) { artesanatos.count { it.quantidade in 1..2 } }
            val esgotadoCount = remember(artesanatos) { artesanatos.count { it.quantidade <= 0 } }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "todos") {
                    WarmFilterChip(
                        label = "Todos ($totalCount)",
                        selected = selectedFilter == EstoqueFiltro.TODOS,
                        onClick = { selectedFilter = EstoqueFiltro.TODOS }
                    )
                }
                item(key = "baixo") {
                    WarmFilterChip(
                        label = "Baixo ($baixoCount)",
                        selected = selectedFilter == EstoqueFiltro.BAIXO,
                        onClick = { selectedFilter = EstoqueFiltro.BAIXO }
                    )
                }
                item(key = "zerado") {
                    WarmFilterChip(
                        label = "Zerado ($esgotadoCount)",
                        selected = selectedFilter == EstoqueFiltro.ESGOTADO,
                        onClick = { selectedFilter = EstoqueFiltro.ESGOTADO }
                    )
                }
            }

            val filteredItems = remember(artesanatos, debouncedQuery, selectedFilter) {
                artesanatos.filter { item ->
                    val matchQuery = debouncedQuery.isBlank() ||
                        item.nome.contains(debouncedQuery, ignoreCase = true) ||
                        item.descricao.contains(debouncedQuery, ignoreCase = true)
                    val matchFilter = when (selectedFilter) {
                        EstoqueFiltro.TODOS -> true
                        EstoqueFiltro.BAIXO -> item.quantidade in 1..2
                        EstoqueFiltro.ESGOTADO -> item.quantidade <= 0
                    }
                    matchQuery && matchFilter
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
                    is ArtesanatoUiState.Loading -> {
                        if (!pullToRefreshState.isRefreshing) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is ArtesanatoUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.Inventory2,
                                title = "Erro ao carregar estoque",
                                message = (uiState as ArtesanatoUiState.Error).message,
                                actionLabel = "Tentar novamente",
                                onAction = { viewModel.getArtesanatos() }
                            )
                        }
                    }
                    else -> {
                        if (filteredItems.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.Inventory2,
                                    title = "Nenhum artesanato encontrado",
                                    message = if (selectedFilter != EstoqueFiltro.TODOS || debouncedQuery.isNotBlank()) {
                                        "Nenhum item corresponde aos filtros ativos."
                                    } else {
                                        "Cadastre peças de artesanato para vender nos bazares."
                                    },
                                    actionLabel = if (selectedFilter != EstoqueFiltro.TODOS || debouncedQuery.isNotBlank()) "Limpar filtros" else null,
                                    onAction = if (selectedFilter != EstoqueFiltro.TODOS || debouncedQuery.isNotBlank()) {
                                        {
                                            searchQuery = ""
                                            debouncedQuery = ""
                                            selectedFilter = EstoqueFiltro.TODOS
                                        }
                                    } else null
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredItems, key = { it.id ?: it.hashCode() }) { item ->
                                    ArtesanatoListItem(
                                        item = item,
                                        onClick = { navController.navigate("${Screen.ArtesanatoEdicao.route}/${item.id}") }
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
                    viewModel.getArtesanatos()
                }
            }

            LaunchedEffect(uiState) {
                if (uiState !is ArtesanatoUiState.Loading) {
                    pullToRefreshState.endRefresh()
                }
            }
        }
    }
}

@Composable
fun ArtesanatoListItem(
    item: ArtesanatoItem,
    onClick: () -> Unit
) {
    val (qtyLabel, qtyBg, qtyFg) = when {
        item.quantidade <= 0 -> Triple("Esgotado", ErrorContainerWarm, ErrorTerracotta)
        item.quantidade < 3 -> Triple("${item.quantidade} un. (Crítico)", WarningContainer, OnWarningContainer)
        else -> Triple("${item.quantidade} un.", SuccessContainer, SuccessGreen)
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
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryContainerWarm),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = BrownPrimary.copy(alpha = 0.65f),
                    modifier = Modifier.size(24.dp)
                )
                if (!item.urlImagem.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.urlImagem)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.nome,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nome,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FormatUtils.formatarMoeda(item.preco),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMutedBrown
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusPill(text = qtyLabel, containerColor = qtyBg, contentColor = qtyFg)
        }
    }
}
