package com.example.ksheera_sagara.ui.register

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ksheera_sagara.components.CustomTextField
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.ksheera_sagara.theme.AppTheme

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        // Back Button
        IconButton(onClick = { navController.navigate("login") }) {
            Icon(Icons.Default.ArrowBack, contentDescription = null)
        }

        Text(
            text = "Create Account",
            fontSize = MaterialTheme.typography.headlineSmall.fontSize,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "JOIN OUR COMMUNITY",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        CustomTextField(
            value = state.fullName,
            onValueChange = viewModel::onFullNameChange,
            placeholder = "Enter full name",
            leadingIcon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            placeholder = "example@farm.com",
            leadingIcon = Icons.Default.Email
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = state.phone,
            onValueChange = viewModel::onPhoneChange,
            placeholder = "+91 XXX XXXXXXX",
            leadingIcon = Icons.Default.Phone
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Cow Section
        Text("NAME OF YOUR COWS", color = Color.Gray)

        Spacer(modifier = Modifier.height(8.dp))

        state.cows.forEachIndexed { index, cow ->
            CustomTextField(
                value = cow,
                onValueChange = { viewModel.updateCow(index, it) },
                placeholder = "Cow ${index + 1} Name",
                leadingIcon = Icons.Default.List
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedButton(
            onClick = { viewModel.addCow() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Cow")
        }

        Spacer(modifier = Modifier.height(20.dp))

        CustomTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            placeholder = "Min. 8 characters",
            leadingIcon = Icons.Default.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { viewModel.showOtpField() },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E7D5A)
            )
        ) {
            Text("Get OTP to Register")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // OTP FIELD (appears after click)
        if (state.showOtpField) {
            CustomTextField(
                value = state.otp,
                onValueChange = viewModel::onOtpChange,
                placeholder = "Enter OTP",
                leadingIcon = Icons.Default.Lock
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    navController.navigate("home")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Verify OTP & Register")
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    val navController = rememberNavController()

    AppTheme {
        RegisterScreen(navController = navController)
    }
}