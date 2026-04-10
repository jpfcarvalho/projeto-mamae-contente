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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.ui.components.*
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoUiState
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoViewModel
import com.projeto.mamaecontente.util.UriUtils
import kotlinx.coroutines.delay

@Composable
fun ArtesanatoCadastroScreen(
    navController: NavController,
    artesanatoId: Int? = null,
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

    // Load data if editing
    LaunchedEffect(artesanatoId) {
        if (artesanatoId != null) {
            viewModel.getArtesanatoById(artesanatoId)
        }
    }

    // Handle UI State
    LaunchedEffect(uiState) {
        when (uiState) {
            is ArtesanatoUiState.SuccessSave -> {
                snackbarHostState.showSnackbar(if (isEditMode) "Artesanato atualizado!" else "Artesanato salvo!")
                delay(1000)
                navController.popBackStack()
                viewModel.resetState()
            }
            is ArtesanatoUiState.SuccessItem -> {
                val item = (uiState as ArtesanatoUiState.SuccessItem).artesanato
                nome = item.nome
                categoria = item.descricao
                preco = (item.preco * 100).toInt().toString() // Revert formatting for input
                quantidade = item.quantidade.toString()
                remoteImageUrl = item.urlImagem
                viewModel.resetState()
            }
            is ArtesanatoUiState.SuccessDelete -> {
                snackbarHostState.showSnackbar("Artesanato excluído!")
                delay(1000)
                navController.popBackStack()
                viewModel.resetState()
            }
            is ArtesanatoUiState.Error -> {
                snackbarHostState.showSnackbar((uiState as ArtesanatoUiState.Error).message)
                viewModel.resetState()
            }
            else -> {}
        }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = if (isEditMode) "Editar Artesanato" else "Cadastro",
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    CustomTextField(value = nome, onValueChange = { nome = it }, label = "Nome")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = categoria, onValueChange = { categoria = it }, label = "Categoria")
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CustomTextField(
                            value = preco,
                            onValueChange = {
                                preco = it.filter { char -> char.isDigit() }
                            },
                            label = "Preço",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = com.projeto.mamaecontente.ui.components.CurrencyVisualTransformation()
                        )
                        CustomTextField(
                            value = quantidade,
                            onValueChange = {
                                quantidade = it.filter { char -> char.isDigit() }
                            },
                            label = "Quantidade",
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

            if (uiState is ArtesanatoUiState.Loading) {
                CircularProgressIndicator()
            } else {
                PrimaryButton(
                    text = if (isEditMode) "Salvar Alterações" else "Salvar",
                    onClick = {
                        val imagePart = imageUri?.let { uri ->
                            UriUtils.uriToMultipart(context, uri, "file")
                        }
                        val priceDouble = preco.toDoubleOrNull()?.div(100.0) ?: 0.0
                        val quantityInt = quantidade.toIntOrNull() ?: 0
                        val item = ArtesanatoItem(
                            id = artesanatoId,
                            nome = nome,
                            descricao = categoria,
                            preco = priceDouble,
                            quantidade = quantityInt,
                            urlImagem = remoteImageUrl
                        )
                        if (isEditMode) {
                            viewModel.updateArtesanato(artesanatoId!!, item, imagePart)
                        } else {
                            viewModel.addArtesanato(item, imagePart)
                        }
                    },
                    enabled = isFormValid
                )

                if (isEditMode) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { viewModel.deleteArtesanato(artesanatoId!!) },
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
