package com.example.ksheera_sagara.ui.profile

data class CowRecordUi(
    val date: String,
    val liters: String,
    val amount: String
)

data class CowProfileUi(
    val name: String,
    val breed: String = "PURE CROSSBREED",
    val records: List<CowRecordUi> = emptyList(),
    val isExpanded: Boolean = false
)

data class ProfileUiState(

    val userName: String = "user",

    val profileTitle: String = "PREMIUM DAIRY FARMER",

    val myCows: Int = 0,

    val totalMilk: String = "0.0",

    val totalMilkUnit: String = "Liters",

    val earnings: String = "₹0",

    val email: String = "",

    val phone: String = "",

    val profileImageUri: String? = null,

    val cows: List<CowProfileUi> = emptyList()
)