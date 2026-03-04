package com.example.mobile_task_2.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_task_2.model.Product
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {

    // 1. The main list of products (Using the new Entity type)
    private val _productList = MutableLiveData<List<Product>>(emptyList())
    val productList: LiveData<List<Product>> = _productList

    // 2. The running total for the invoice
    private val _totalInvoiceAmount = MutableLiveData<Double>(0.0)
    val totalInvoiceAmount: LiveData<Double> = _totalInvoiceAmount

    // 3. Error and status messages
    private val _errorStatus = MutableLiveData<String?>()
    val errorStatus: LiveData<String?> = _errorStatus

    /**
     * Corrected addProduct function to match the Room Entity:
     * - id is now an Int (0 for auto-generation)
     * - itemName matches Entity
     * - itemId matches Entity
     * - finalPrice matches Entity
     */
    fun addProduct(name: String, idString: String, priceStr: String, taxStr: String): Boolean {
        // Validation
        if (name.isBlank() || idString.isBlank() || priceStr.isBlank() || taxStr.isBlank()) {
            _errorStatus.value = "All fields are required"
            return false
        }

        val priceValue = priceStr.toDoubleOrNull()
        val taxValue = taxStr.toDoubleOrNull()

        if (priceValue == null || priceValue <= 0) {
            _errorStatus.value = "Enter a valid price"
            return false
        }

        if (taxValue == null || taxValue < 0 || taxValue > 100) {
            _errorStatus.value = "Enter a valid tax (0-100)"
            return false
        }

        // Calculate the final price
        val calculatedFinalPrice = priceValue + (priceValue * taxValue / 100.0)

        // FIX: Creating Product with the correct 6 parameters and types
        val newProduct = Product(
            id = 0,               // Int: 0 triggers Room's auto-increment
            itemName = name,      // String
            itemId = idString,    // String
            price = priceValue,   // Double
            tax = taxValue,       // Double
            finalPrice = calculatedFinalPrice // Double
        )

        val currentList = _productList.value.orEmpty().toMutableList()

        // FIX: itemId (String) check instead of id (Int)
        if (currentList.any { it.itemId == idString }) {
            _errorStatus.value = "Product ID already exists"
            return false
        }

        currentList.add(newProduct)
        updateState(currentList)
        _errorStatus.value = "Product saved!"
        return true
    }

    fun deleteProduct(product: Product) {
        val currentList = _productList.value.orEmpty().toMutableList()
        currentList.remove(product)
        updateState(currentList)
    }

    /**
     * Helper to refresh the list and the total invoice amount.
     * FIX: Uses .finalPrice instead of .totalWithTax
     */
    private fun updateState(newList: List<Product>) {
        _productList.value = newList
        _totalInvoiceAmount.value = newList.sumOf { it.finalPrice }
    }
}