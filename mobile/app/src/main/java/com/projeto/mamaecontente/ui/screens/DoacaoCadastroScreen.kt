package com.projeto.mamaecontente.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.Genero
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.ImageSelector
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.DoacaoEvent
import com.projeto.mamaecontente.ui.viewmodel.DoacaoUiState
import com.projeto.mamaecontente.ui.viewmodel.DoacaoViewModel
import com.projeto.mamaecontente.util.UriUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoacaoCadastroScreen(
    navController: NavController,
    doacaoId: Long? = null,
    viewModel: DoacaoViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var nome by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var tamanho by remember { mutableStateOf<Tamanho?>(null) }
    var genero by remember { mutableStateOf(Genero.U) }
    var quantidade by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var remoteImageUrl by remember { mutableStateOf("") }

    var expandedTamanho by remember { mutableStateOf(false) }
    var expandedGenero by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val isEditMode = doacaoId != null
    var showDeleteDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> imageUri = uri }
    )

    val isFormValid by remember {
        derivedStateOf {
            nome.isNotBlank() &&
                categoria.isNotBlank() &&
                quantidade.isNotBlank() &&
                (!categoria.contains("Roupa", ignoreCase = true) || tamanho != null)
        }
    }

    LaunchedEffect(doacaoId) {
        if (doacaoId != null) {
            viewModel.getDoacaoById(doacaoId)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is DoacaoEvent.SuccessSave -> {
                    snackbarHostState.showSnackbar(if (isEditMode) "Doação atualizada!" else "Doação cadastrada!")
                    delay(800)
                    navController.popBackStack()
                }
                is DoacaoEvent.SuccessItem -> {
                    val item = event.doacao
                    nome = item.nome
                    categoria = item.categoria
                    tamanho = item.tamanho
                    genero = item.genero
                    quantidade = item.quantidadeEstoque.toString()
                    remoteImageUrl = item.urlImagem ?: ""
                }
                is DoacaoEvent.SuccessDelete -> {
                    snackbarHostState.showSnackbar("Doação excluída!")
                    delay(800)
                    navController.popBackStack()
                }
                is DoacaoEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = if (isEditMode) "Editar Doação" else "Nova Doação",
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                border = BorderStroke(1.dp, WarmOutline)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Dados do item doado",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome do item") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = categoria,
                        onValueChange = {
                            categoria = it
                            if (!it.contains("Roupa", ignoreCase = true)) {
                                tamanho = null
                            }
                        },
                        label = { Text("Categoria (ex: Roupas, Fraldas)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (categoria.contains("Roupa", ignoreCase = true)) {
                        ExposedDropdownMenuBox(
                            expanded = expandedTamanho,
                            onExpandedChange = { expandedTamanho = it }
                        ) {
                            OutlinedTextField(
                                value = tamanho?.descricao ?: "Selecione o tamanho",
                                onValueChange = {},
                                label = { Text("Tamanho") },
                                readOnly = true,
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTamanho) }
                            )
                            ExposedDropdownMenu(
                                expanded = expandedTamanho,
                                onDismissRequest = { expandedTamanho = false }
                            ) {
                                Tamanho.entries.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text(t.descricao) },
                                        onClick = {
                                            tamanho = t
                                            expandedTamanho = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = expandedGenero,
                            onExpandedChange = { expandedGenero = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = genero.descricao,
                                onValueChange = {},
                                label = { Text("Gênero") },
                                readOnly = true,
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGenero) }
                            )
                            ExposedDropdownMenu(
                                expanded = expandedGenero,
                                onDismissRequest = { expandedGenero = false }
                            ) {
                                Genero.entries.forEach { g ->
                                    DropdownMenuItem(
                                        text = { Text(g.descricao) },
                                        onClick = {
                                            genero = g
                                            expandedGenero = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = quantidade,
                            onValueChange = { if (it.all { char -> char.isDigit() }) quantidade = it },
                            label = { Text("Qtd. estoque") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    Text(
                        text = "Foto do item (opcional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMutedBrown
                    )
                    ImageSelector(
                        imageUri = imageUri?.toString() ?: remoteImageUrl,
                        onImageSelected = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }

            if (uiState is DoacaoUiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = {
                        val imagePart = imageUri?.let { uri ->
                            UriUtils.uriToMultipart(context, uri, "file")
                        }
                        val qtdInt = quantidade.toIntOrNull() ?: 0
                        val novaDoacao = ItemDoacao(
                            id = doacaoId,
                            nome = nome.trim(),
                            categoria = categoria.trim(),
                            tamanho = tamanho,
                            genero = genero,
                            quantidadeEstoque = qtdInt,
                            urlImagem = remoteImageUrl
                        )
                        if (isEditMode && doacaoId != null) {
                            viewModel.updateDoacao(doacaoId, novaDoacao, imagePart)
                        } else {
                            viewModel.addDoacao(novaDoacao, imagePart)
                        }
                    },
                    enabled = isFormValid,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (isEditMode) "Salvar Alterações" else "Cadastrar Doação",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isEditMode) {
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ErrorTerracotta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorTerracotta)
                    ) {
                        Text("Excluir Item", fontWeight = FontWeight.SemiBold)
                    }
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
                        doacaoId?.let { viewModel.deleteDoacao(it) }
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
