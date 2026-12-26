package com.projeto.mamaecontente.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.ui.components.CurrencyVisualTransformation
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.WarmBottomActionBar
import com.projeto.mamaecontente.ui.components.WarmLabeledTextField
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoEvent
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoUiState
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoViewModel
import com.projeto.mamaecontente.util.UriUtils
import kotlinx.coroutines.delay

@Composable
fun ArtesanatoCadastroScreen(
    navController: NavController,
    artesanatoId: Long? = null,
    viewModel: ArtesanatoViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var nome by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var preco by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var remoteImageUrl by remember { mutableStateOf("") }

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditMode = artesanatoId != null
    var showDeleteDialog by remember { mutableStateOf(false) }

    val isFormValid by remember {
        derivedStateOf {
            nome.isNotBlank() &&
                categoria.isNotBlank() &&
                preco.isNotBlank() &&
                quantidade.isNotBlank()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> imageUri = uri }
    )

    LaunchedEffect(artesanatoId) {
        if (artesanatoId != null) {
            viewModel.getArtesanatoById(artesanatoId)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ArtesanatoEvent.SuccessSave -> {
                    snackbarHostState.showSnackbar(if (isEditMode) "Artesanato atualizado!" else "Artesanato salvo!")
                    delay(800)
                    navController.popBackStack()
                }
                is ArtesanatoEvent.SuccessItem -> {
                    val item = event.artesanato
                    nome = item.nome
                    categoria = item.descricao
                    preco = Math.round(item.preco * 100.0).toString()
                    quantidade = item.quantidade.toString()
                    remoteImageUrl = item.urlImagem ?: ""
                }
                is ArtesanatoEvent.SuccessDelete -> {
                    snackbarHostState.showSnackbar("Artesanato excluído!")
                    delay(800)
                    navController.popBackStack()
                }
                is ArtesanatoEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    val currentPhoto = imageUri?.toString() ?: remoteImageUrl.takeIf { it.isNotBlank() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = if (isEditMode) "Editar Artesanato" else "Novo Artesanato",
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (uiState !is ArtesanatoUiState.Loading) {
                WarmBottomActionBar(
                    text = if (isEditMode) "Salvar Alterações" else "Salvar Artesanato",
                    enabled = isFormValid,
                    onClick = {
                        val imagePart = imageUri?.let { uri ->
                            UriUtils.uriToMultipart(context, uri, "file")
                        }
                        val priceDouble = preco.toDoubleOrNull()?.div(100.0) ?: 0.0
                        val quantityInt = quantidade.toIntOrNull() ?: 0
                        val item = ArtesanatoItem(
                            id = artesanatoId,
                            nome = nome.trim(),
                            descricao = categoria.trim(),
                            preco = priceDouble,
                            quantidade = quantityInt,
                            urlImagem = remoteImageUrl
                        )
                        if (isEditMode && artesanatoId != null) {
                            viewModel.updateArtesanato(artesanatoId, item, imagePart)
                        } else {
                            viewModel.addArtesanato(item, imagePart)
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clickable(
                        enabled = uiState !is ArtesanatoUiState.Loading,
                        role = androidx.compose.ui.semantics.Role.Button,
                        onClickLabel = if (currentPhoto != null) "Alterar foto do artesanato" else "Adicionar foto do artesanato"
                    ) {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                color = PrimaryContainerWarm,
                border = BorderStroke(1.dp, BrownPrimary)
            ) {
                if (currentPhoto != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = currentPhoto,
                            contentDescription = "Foto do artesanato",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = BrownPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Adicionar foto do artesanato",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }
            }

            val isLoading = uiState is ArtesanatoUiState.Loading
            WarmLabeledTextField(
                label = "Nome do artesanato *",
                value = nome,
                onValueChange = { nome = it },
                enabled = !isLoading,
                placeholder = "Ex: Manta de Tricô Bebê"
            )

            WarmLabeledTextField(
                label = "Descrição *",
                value = categoria,
                onValueChange = { categoria = it },
                enabled = !isLoading,
                placeholder = "Ex: Lã antialérgica bege • 90x90cm",
                singleLine = false
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WarmLabeledTextField(
                    label = "Preço unitário (R$) *",
                    value = preco,
                    onValueChange = { preco = it.filter { char -> char.isDigit() }.take(CurrencyVisualTransformation.MAX_DIGITS) },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = CurrencyVisualTransformation()
                )
                WarmLabeledTextField(
                    label = "Quantidade inicial *",
                    value = quantidade,
                    onValueChange = { quantidade = it.filter { char -> char.isDigit() } },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            if (uiState is ArtesanatoUiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            if (isEditMode && uiState !is ArtesanatoUiState.Loading) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ErrorTerracotta),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorTerracotta)
                ) {
                    Text("Excluir Artesanato", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar Exclusão") },
            text = { Text("Tem certeza que deseja excluir este item? Esta ação não pode ser desfeita.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        artesanatoId?.let { viewModel.deleteArtesanato(it) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorTerracotta)
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
