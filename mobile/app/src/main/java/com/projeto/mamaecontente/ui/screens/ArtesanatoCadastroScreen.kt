package com.projeto.mamaecontente.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.ImageSelector
import com.projeto.mamaecontente.ui.components.PrimaryButton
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

    // Load data if editing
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
                    delay(1000)
                    navController.popBackStack()
                }
                is ArtesanatoEvent.SuccessItem -> {
                    val item = event.artesanato
                    nome = item.nome
                    categoria = item.descricao
                    preco = (item.preco * 100).toInt().toString()
                    quantidade = item.quantidade.toString()
                    remoteImageUrl = item.urlImagem ?: ""
                }
                is ArtesanatoEvent.SuccessDelete -> {
                    snackbarHostState.showSnackbar("Artesanato excluído!")
                    delay(1000)
                    navController.popBackStack()
                }
                is ArtesanatoEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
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
                    CustomTextField(value = categoria, onValueChange = { categoria = it }, label = "Descrição")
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
                        viewModel.deleteArtesanato(artesanatoId!!)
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
