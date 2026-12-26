package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmFilterChip
import com.projeto.mamaecontente.ui.components.TopActionPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorContainerWarm
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SecondaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.SurfaceVariantWarm
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.AdminUserListUiState
import com.projeto.mamaecontente.ui.viewmodel.AdminUserListViewModel

private enum class UserFilter { TODOS, ONLINE, INATIVOS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserListScreen(
    navController: NavController,
    viewModel: AdminUserListViewModel = hiltViewModel(),
    onUserClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(UserFilter.TODOS) }
    var userPendingLogout by remember { mutableStateOf<AdminUser?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadUsers()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearActionMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DefaultTopAppBar(
                title = "Voluntários",
                navController = navController,
                actions = {
                    TopActionPill(
                        label = "Novo",
                        icon = Icons.Default.Add,
                        onClick = { navController.navigate(Screen.AdminUserForm.route) }
                    )
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is AdminUserListUiState.Loading, is AdminUserListUiState.Idle -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is AdminUserListUiState.Error -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    WarmEmptyState(
                        icon = Icons.Default.Warning,
                        title = "Erro ao carregar voluntários",
                        message = state.message,
                        actionLabel = "Tentar novamente",
                        onAction = { viewModel.loadUsers() }
                    )
                }
            }
            is AdminUserListUiState.Success -> {
                val allUsers = state.users
                val onlineCount = allUsers.count { it.online }
                val inactiveCount = allUsers.count { !it.enabled }

                val filtered = allUsers.filter { u ->
                    val matchesFilter = when (selectedFilter) {
                        UserFilter.TODOS -> true
                        UserFilter.ONLINE -> u.online
                        UserFilter.INATIVOS -> !u.enabled
                    }
                    val q = searchQuery.trim()
                    val matchesQuery = q.isEmpty() ||
                        u.firstName.orEmpty().contains(q, ignoreCase = true) ||
                        u.lastName.orEmpty().contains(q, ignoreCase = true) ||
                        u.username.contains(q, ignoreCase = true) ||
                        u.email.orEmpty().contains(q, ignoreCase = true) ||
                        u.presetName.orEmpty().contains(q, ignoreCase = true)
                    matchesFilter && matchesQuery
                }

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar por nome, e-mail ou perfil...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WarmFilterChip(
                            selected = selectedFilter == UserFilter.TODOS,
                            onClick = { selectedFilter = UserFilter.TODOS },
                            label = "Todos (${allUsers.size})"
                        )
                        WarmFilterChip(
                            selected = selectedFilter == UserFilter.ONLINE,
                            onClick = { selectedFilter = UserFilter.ONLINE },
                            label = "Online ($onlineCount)"
                        )
                        WarmFilterChip(
                            selected = selectedFilter == UserFilter.INATIVOS,
                            onClick = { selectedFilter = UserFilter.INATIVOS },
                            label = "Inativos ($inactiveCount)"
                        )
                    }

                    if (filtered.isEmpty()) {
                        WarmEmptyState(
                            icon = Icons.Default.People,
                            title = "Nenhum voluntário encontrado",
                            message = "Tente limpar a busca ou cadastrar uma nova voluntária."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(filtered, key = { it.id }) { user ->
                                VolunteerSessionCard(
                                    user = user,
                                    onEditAccess = { onUserClick(user.id) },
                                    onRequestLogout = { userPendingLogout = user }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    userPendingLogout?.let { target ->
        val fullName = target.displayName()
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { userPendingLogout = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ErrorContainerWarm,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = ErrorTerracotta,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Text(
                    text = "Encerrar sessão ativa?",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = "$fullName será desconectado(a) imediatamente e precisará fazer login novamente.",
                    fontSize = 13.sp,
                    color = TextMutedBrown
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = InfoBlueContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Esta ação será registrada automaticamente na Auditoria (_aud).",
                        color = OnInfoBlueContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { userPendingLogout = null },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WarmOutline),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancelar", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            viewModel.revokeUserSessions(target.id, fullName)
                            userPendingLogout = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ErrorTerracotta,
                            contentColor = White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Encerrar agora", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun VolunteerSessionCard(
    user: AdminUser,
    onEditAccess: () -> Unit,
    onRequestLogout: () -> Unit
) {
    val fullName = user.displayName()
    val preset = user.presetName?.takeIf { it.isNotBlank() } ?: "Sem perfil"
    val lastLoginText = user.lastLoginAt?.let { "Último login: ${formatAuditShortTime(it)}" }
        ?: "Sem registro de login"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = user.email?.takeIf { it.isNotBlank() } ?: "@${user.username}",
                        fontSize = 12.sp,
                        color = TextMutedBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    text = if (user.online) "• Online" else "• Offline",
                    containerColor = if (user.online) SuccessContainer else SurfaceVariantWarm,
                    contentColor = if (user.online) SuccessGreen else TextMutedBrown
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = preset,
                    containerColor = PrimaryContainerWarm,
                    contentColor = BrownPrimary
                )
                Text(
                    text = lastLoginText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEditAccess,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryContainerWarm,
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Editar acesso", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                if (user.online) {
                    OutlinedButton(
                        onClick = onRequestLogout,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ErrorTerracotta),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ErrorContainerWarm,
                            contentColor = ErrorTerracotta
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Encerrar sessão", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
