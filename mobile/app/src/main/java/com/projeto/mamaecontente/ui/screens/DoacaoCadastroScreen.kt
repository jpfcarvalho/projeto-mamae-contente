package com.projeto.mamaecontente.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.Genero
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.ImageSelector
import com.projeto.mamaecontente.ui.components.PrimaryButton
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
                    snackbarHostState.showSnackbar(if (isEditMode) "Doação atualizada com sucesso!" else "Doação cadastrada com sucesso!")
                    delay(1000)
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
                    snackbarHostState.showSnackbar("Doação excluída com sucesso!")
                    delay(1000)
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
                title = if (isEditMode) "Editar Doação" else "Cadastrar Doação",
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppLogo(modifier = Modifier.height(100.dp).padding(bottom = 24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    CustomTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = "Nome do Item"
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    CustomTextField(
                        value = categoria,
                        onValueChange = { categoria = it },
                        label = "Categoria (ex: Roupas, Fraldas)"
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (categoria.contains("Roupa", ignoreCase = true)) {
                        Column {
                            Text(text = "Tamanho", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            ExposedDropdownMenuBox(
                                expanded = expandedTamanho,
                                onExpandedChange = { expandedTamanho = it }
                            ) {
                                OutlinedTextField(
                                    value = tamanho?.descricao ?: "Selecione",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTamanho) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.background,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                    )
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
                        Spacer(modifier = Modifier.height(16.dp))
                    } else {
                        tamanho = null
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Gênero", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            ExposedDropdownMenuBox(
                                expanded = expandedGenero,
                                onExpandedChange = { expandedGenero = it }
                            ) {
                                OutlinedTextField(
                                    value = genero.name,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGenero) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.background,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                    )
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedGenero,
                                    onDismissRequest = { expandedGenero = false }
                                ) {
                                    Genero.entries.forEach { g ->
                                        DropdownMenuItem(
                                            text = { Text(g.name) },
                                            onClick = {
                                                genero = g
                                                expandedGenero = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        CustomTextField(
                            value = quantidade,
                            onValueChange = { if (it.all { char -> char.isDigit() }) quantidade = it },
                            label = "Qtd. Estoque",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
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

            Spacer(modifier = Modifier.height(32.dp))

            if (uiState is DoacaoUiState.Loading) {
                CircularProgressIndicator()
            } else {
                PrimaryButton(
                    text = if (isEditMode) "Salvar Alterações" else "Cadastrar",
                    onClick = {
                        val imagePart = imageUri?.let { uri ->
                            UriUtils.uriToMultipart(context, uri, "file")
                        }
                        val qtdInt = quantidade.toIntOrNull() ?: 0
                        val novaDoacao = ItemDoacao(
                            id = doacaoId,
                            nome = nome,
                            categoria = categoria,
                            tamanho = tamanho,
                            genero = genero,
                            quantidadeEstoque = qtdInt,
                            urlImagem = remoteImageUrl
                        )
                        if (isEditMode) {
                            viewModel.updateDoacao(doacaoId!!, novaDoacao, imagePart)
                        } else {
                            viewModel.addDoacao(novaDoacao, imagePart)
                        }
                    },
                    enabled = isFormValid
                )

                if (isEditMode) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Excluir Item")
                    }
                }
            }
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
                        viewModel.deleteDoacao(doacaoId!!)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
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
