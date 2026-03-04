package com.example.mobile_task_2

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobile_task_2.data.ProductDatabase
import com.example.mobile_task_2.databinding.ActivityAddEditBinding
import com.example.mobile_task_2.model.Product
import kotlinx.coroutines.launch

class AddEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditBinding
    private lateinit var database: ProductDatabase

    // -1 means we are Adding. Any other number means we are Editing.
    private var currentProductId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = ProductDatabase.getDatabase(this)

        // 1. Check if we arrived here to EDIT an existing product
        currentProductId = intent.getIntExtra("PRODUCT_ID", -1)

        if (currentProductId != -1) {
            // EDIT MODE: Change titles and load data
            binding.tvScreenTitle.text = "Edit Product"
            binding.btnSave.text = "Update"
            loadProductData(currentProductId)
        } else {
            // ADD MODE
            binding.tvScreenTitle.text = "Add New Product"
        }

        binding.btnSave.setOnClickListener { saveOrUpdateProduct() }
        binding.btnClear.setOnClickListener { clearFields() }
    }

    private fun loadProductData(id: Int) {
        lifecycleScope.launch {
            // Fetch the specific product using the new DAO method we made
            val product = database.productDao().getProductById(id)

            // If we found it, fill the UI fields
            product?.let {
                binding.etItemName.setText(it.itemName)
                binding.etItemId.setText(it.itemId)
                binding.etPrice.setText(it.price.toString())
                binding.etTax.setText(it.tax.toString())
            }
        }
    }

    private fun saveOrUpdateProduct() {
        val name = binding.etItemName.text?.toString()?.trim() ?: ""
        val itemIdString = binding.etItemId.text?.toString()?.trim() ?: ""
        val price = binding.etPrice.text?.toString()?.toDoubleOrNull() ?: 0.0
        val tax = binding.etTax.text?.toString()?.toDoubleOrNull() ?: 0.0

        if (name.isBlank() || itemIdString.isBlank()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Move the database check inside the coroutine
        lifecycleScope.launch {
            // 1. Check if this Item ID already exists in the database
            val existingProduct = database.productDao().getProductByItemId(itemIdString)

            // 2. If it exists, AND it's not the exact product we are currently editing, block it!
            if (existingProduct != null && existingProduct.id != currentProductId) {
                runOnUiThread {
                    Toast.makeText(this@AddEditActivity, "Error: Item ID already exists!", Toast.LENGTH_LONG).show()
                }
                return@launch // Stop saving right here
            }

            // 3. If we pass the check, calculate the price and save
            val finalPrice = price + (price * tax / 100)

            val product = Product(
                id = if (currentProductId == -1) 0 else currentProductId,
                itemName = name,
                itemId = itemIdString,
                price = price,
                tax = tax,
                finalPrice = finalPrice
            )

            if (currentProductId == -1) {
                database.productDao().insertProduct(product)
                runOnUiThread { Toast.makeText(this@AddEditActivity, "Saved!", Toast.LENGTH_SHORT).show() }
            } else {
                database.productDao().updateProduct(product)
                runOnUiThread { Toast.makeText(this@AddEditActivity, "Updated!", Toast.LENGTH_SHORT).show() }
            }

            // Close this screen and return to MainActivity
            finish()
        }
    }

    private fun clearFields() {
        binding.etItemName.text?.clear()
        binding.etItemId.text?.clear()
        binding.etPrice.text?.clear()
        binding.etTax.text?.clear()
    }
}