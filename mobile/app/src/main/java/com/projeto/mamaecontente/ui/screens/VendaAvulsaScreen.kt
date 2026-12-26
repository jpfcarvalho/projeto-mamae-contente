package com.projeto.mamaecontente.ui.screens

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.viewmodel.VendaViewModel

@Composable
fun VendaAvulsaScreen(
    navController: NavController,
    viewModel: VendaViewModel = hiltViewModel()
) {
    PdvVendaScreenContent(
        title = "Venda Avulsa",
        checkoutTitle = "Finalizar Venda Avulsa",
        navController = navController,
        viewModel = viewModel,
        onConfirmVenda = { forma, nomeCliente, status ->
            viewModel.finalizarVendaAvulsa(forma, nomeCliente, status)
        }
    )
}
