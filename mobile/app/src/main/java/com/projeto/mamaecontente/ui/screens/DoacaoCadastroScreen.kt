package com.projeto.mamaecontente.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.projeto.mamaecontente.ui.components.*
import com.projeto.mamaecontente.ui.viewmodel.DoacaoUiState
import com.projeto.mamaecontente.ui.viewmodel.DoacaoViewModel
import com.projeto.mamaecontente.util.UriUtils
import kotlinx.coroutines.delay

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

    val snackbarHostState = remember { SnackbarHostState() }
    val isEditMode = doacaoId != null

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

    LaunchedEffect(uiState) {
        when (uiState) {
            is DoacaoUiState.SuccessSave -> {
                snackbarHostState.showSnackbar(if (isEditMode) "Doação atualizada com sucesso!" else "Doação cadastrada com sucesso!")
                delay(1000)
                navController.popBackStack()
                viewModel.resetState()
            }
            is DoacaoUiState.SuccessItem -> {
                val item = (uiState as DoacaoUiState.SuccessItem).doacao
                nome = item.nome
                categoria = item.categoria
                tamanho = item.tamanho
                genero = item.genero
                quantidade = item.quantidadeEstoque.toString()
                remoteImageUrl = item.urlImagem ?: ""
                viewModel.resetState()
            }
            is DoacaoUiState.SuccessDelete -> {
                snackbarHostState.showSnackbar("Doação excluída com sucesso!")
                delay(1000)
                navController.popBackStack()
                viewModel.resetState()
            }
            is DoacaoUiState.Error -> {
                snackbarHostState.showSnackbar((uiState as DoacaoUiState.Error).message)
                viewModel.resetState()
            }
            else -> {}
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
                        CustomTextField(
                            value = tamanho?.name ?: "",
                            onValueChange = { val input = it.uppercase()
                                              tamanho = Tamanho.entries.find { t -> t.name == input } },
                            label = "Tamanho (RN, P, M, G)"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    } else {
                        tamanho = null
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CustomTextField(
                            value = genero.name,
                            onValueChange = { val input = it.uppercase()
                                              if (input in listOf("M", "F", "U")) genero = Genero.valueOf(input) },
                            label = "Gênero (M, F, U)",
                            modifier = Modifier.weight(1f)
                        )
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
                        onClick = { viewModel.deleteDoacao(doacaoId!!) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Excluir Item")
                    }
                }
            }
        }
    }
}
